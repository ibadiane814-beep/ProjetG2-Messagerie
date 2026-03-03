package com.messagerie.server;

import com.messagerie.protocol.Packet;
import com.messagerie.util.HibernateUtil;
import com.messagerie.util.ServerLogger;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Serveur principal — gère les connexions entrantes (RG11, RG12).
 */
public class MainServer {

    private static final int PORT = 5000;

    // Map username -> ClientHandler des clients connectés (RG3)
    private final Map<String, ClientHandler> connectedClients = new ConcurrentHashMap<>();

    private ServerSocket serverSocket;
    private volatile boolean running = true;

    public static void main(String[] args) {
        new MainServer().start();
    }

    public void start() {
        // Initialiser Hibernate
        HibernateUtil.getSessionFactory();
        ServerLogger.logInfo("Hibernate initialisé.");

        try {
            serverSocket = new ServerSocket(PORT);
            ServerLogger.logInfo("Serveur démarré sur le port " + PORT);
            ServerLogger.logInfo("En attente de connexions...");

            // Hook arrêt propre
            Runtime.getRuntime().addShutdownHook(new Thread(this::stop));

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ServerLogger.logInfo("Nouvelle connexion depuis " + clientSocket.getInetAddress());
                    ClientHandler handler = new ClientHandler(clientSocket, this);
                    Thread thread = new Thread(handler);
                    thread.setDaemon(true);
                    thread.start();
                } catch (IOException e) {
                    if (running) ServerLogger.logError("Erreur accept : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            ServerLogger.logError("Impossible de démarrer le serveur : " + e.getMessage());
        }
    }

    public void stop() {
        running = false;
        ServerLogger.logInfo("Arrêt du serveur...");
        // Notifier tous les clients
        connectedClients.values().forEach(handler -> {
            try { handler.send(new Packet(Packet.Type.SERVER_SHUTDOWN)); } catch (IOException ignored) {}
        });
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        HibernateUtil.shutdown();
        ServerLogger.logInfo("Serveur arrêté.");
    }

    public void registerClient(String username, ClientHandler handler) {
        connectedClients.put(username, handler);
    }

    public void removeClient(String username) {
        connectedClients.remove(username);
    }

    public ClientHandler getClient(String username) {
        return connectedClients.get(username);
    }

    public boolean isConnected(String username) {
        return connectedClients.containsKey(username);
    }

    /**
     * Diffuse un changement de statut à tous les clients connectés.
     */
    public void broadcastStatusChange(String username, String status) {
        Packet p = new Packet(Packet.Type.MEMBER_STATUS_CHANGED);
        p.setSenderUsername(username);
        p.setContent(status);
        connectedClients.values().forEach(handler -> {
            try { handler.send(p); } catch (IOException ignored) {}
        });
    }
}
