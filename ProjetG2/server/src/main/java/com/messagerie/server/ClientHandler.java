package com.messagerie.server;

import com.messagerie.model.Message;
import com.messagerie.model.User;
import com.messagerie.protocol.MessageDTO;
import com.messagerie.protocol.Packet;
import com.messagerie.protocol.UserDTO;
import com.messagerie.repository.UserRepository;
import com.messagerie.service.AuthService;
import com.messagerie.service.MessageService;
import com.messagerie.util.ServerLogger;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.stream.Collectors;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final MainServer server;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;

    private final AuthService authService = new AuthService();
    private final MessageService messageService = new MessageService();
    private final UserRepository userRepository = new UserRepository();

    public ClientHandler(Socket socket, MainServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in  = new ObjectInputStream(socket.getInputStream());

            Packet packet;
            while ((packet = (Packet) in.readObject()) != null) {
                handlePacket(packet);
            }
        } catch (EOFException | java.net.SocketException e) {
            handleDisconnect();
        } catch (Exception e) {
            ServerLogger.logError("ERREUR : " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            handleDisconnect();
        } finally {
            closeConnection();
        }
    }

    private void handlePacket(Packet packet) throws IOException {
        switch (packet.getType()) {
            case REGISTER     -> handleRegister(packet);
            case LOGIN        -> handleLogin(packet);
            case LOGOUT       -> handleLogout();
            case SEND_MESSAGE -> handleSendMessage(packet);
            case GET_MEMBERS  -> handleGetMembers();
            case GET_HISTORY  -> handleGetHistory(packet);
            default -> sendError("Paquet inconnu : " + packet.getType());
        }
    }

    private void handleRegister(Packet p) throws IOException {
        try {
            ServerLogger.logInfo("Tentative inscription : " + p.getSenderUsername());
            authService.register(p.getSenderUsername(), p.getContent(), p.getRole());
            ServerLogger.logInfo("Inscription OK, envoi réponse...");
            Packet resp = new Packet(Packet.Type.REGISTER_SUCCESS);
            send(resp);
            ServerLogger.logInfo("Réponse envoyée !");
        } catch (Exception e) {
            ServerLogger.logError("Erreur inscription : " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            Packet resp = new Packet(Packet.Type.REGISTER_FAILURE);
            resp.setContent(e.getMessage());
            send(resp);
        }
    }

    private void handleLogin(Packet p) throws IOException {
        if (server.isConnected(p.getSenderUsername())) {
            Packet resp = new Packet(Packet.Type.AUTH_FAILURE);
            resp.setContent("Cet utilisateur est déjà connecté.");
            send(resp);
            return;
        }
        try {
            User user = authService.login(p.getSenderUsername(), p.getContent());
            this.username = user.getUsername();
            server.registerClient(username, this);

            Packet resp = new Packet(Packet.Type.AUTH_SUCCESS);
            resp.setSenderUsername(username);
            resp.setRole(user.getRole().name());
            send(resp);

            ServerLogger.logConnect(username);
            deliverPendingMessages();
            server.broadcastStatusChange(username, "ONLINE");

        } catch (Exception e) {
            ServerLogger.logError("LOGIN ERREUR : " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            Packet resp = new Packet(Packet.Type.AUTH_FAILURE);
            resp.setContent(e.getMessage());
            send(resp);
        }
    }

    private void handleLogout() {
        handleDisconnect();
    }

    private void handleSendMessage(Packet p) throws IOException {
        if (username == null) { sendError("Non authentifié."); return; }
        try {
            Message msg = messageService.sendMessage(
                    p.getSenderUsername(), p.getReceiverUsername(), p.getContent());
            ServerLogger.logMessage(p.getSenderUsername(), p.getReceiverUsername());

            ClientHandler receiverHandler = server.getClient(p.getReceiverUsername());
            if (receiverHandler != null) {
                Packet delivery = new Packet(Packet.Type.RECEIVE_MESSAGE);
                delivery.setSenderUsername(p.getSenderUsername());
                delivery.setReceiverUsername(p.getReceiverUsername());
                delivery.setContent(p.getContent());
                delivery.setData(toDTO(msg));
                receiverHandler.send(delivery);
                messageService.markAsReceived(msg.getId());
            }

            Packet confirm = new Packet(Packet.Type.RECEIVE_MESSAGE);
            confirm.setSenderUsername(p.getSenderUsername());
            confirm.setReceiverUsername(p.getReceiverUsername());
            confirm.setContent(p.getContent());
            confirm.setData(toDTO(msg));
            send(confirm);

        } catch (Exception e) {
            sendError(e.getMessage());
        }
    }

    private void handleGetMembers() throws IOException {
        List<User> users = userRepository.findAll();
        List<UserDTO> dtos = users.stream().map(u -> new UserDTO(
                u.getId(),
                u.getUsername(),
                u.getRole().name(),
                u.getStatus().name(),
                u.getDateCreation() != null ? u.getDateCreation().toString() : ""
        )).collect(Collectors.toList());

        Packet resp = new Packet(Packet.Type.MEMBERS_LIST);
        resp.setData(dtos);
        send(resp);
    }

    private void handleGetHistory(Packet p) throws IOException {
        if (username == null) { sendError("Non authentifié."); return; }
        List<Message> messages = messageService.getConversation(username, p.getReceiverUsername());
        List<MessageDTO> dtos = messages.stream().map(this::toDTO).collect(Collectors.toList());
        Packet resp = new Packet(Packet.Type.HISTORY_RESPONSE);
        resp.setData(dtos);
        send(resp);
    }

    private void deliverPendingMessages() {
        List<Message> pending = messageService.getPendingMessages(username);
        for (Message msg : pending) {
            try {
                Packet p = new Packet(Packet.Type.RECEIVE_MESSAGE);
                p.setSenderUsername(msg.getSender().getUsername());
                p.setReceiverUsername(username);
                p.setContent(msg.getContenu());
                p.setData(toDTO(msg));
                send(p);
                messageService.markAsReceived(msg.getId());
            } catch (IOException e) {
                ServerLogger.logError("Livraison message : " + e.getMessage());
            }
        }
    }

    private void handleDisconnect() {
        if (username != null) {
            authService.logout(username);
            server.removeClient(username);
            server.broadcastStatusChange(username, "OFFLINE");
            ServerLogger.logDisconnect(username);
            username = null;
        }
    }

    public synchronized void send(Packet packet) throws IOException {
        out.writeObject(packet);
        out.flush();
        out.reset();
    }

    private void sendError(String msg) throws IOException {
        Packet p = new Packet(Packet.Type.ERROR);
        p.setContent(msg);
        send(p);
    }

    private void closeConnection() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    private MessageDTO toDTO(Message m) {
        MessageDTO dto = new MessageDTO();
        dto.setId(m.getId());
        dto.setSenderUsername(m.getSender().getUsername());
        dto.setReceiverUsername(m.getReceiver().getUsername());
        dto.setContenu(m.getContenu());
        dto.setDateEnvoi(m.getDateEnvoi() != null ? m.getDateEnvoi().toString() : "");
        dto.setStatut(m.getStatut().name());
        return dto;
    }

    public String getUsername() { return username; }
}