package com.messagerie.controller;

import com.messagerie.MainApp;
import com.messagerie.protocol.MessageDTO;
import com.messagerie.protocol.Packet;
import com.messagerie.protocol.UserDTO;
import com.messagerie.service.ClientSession;
import com.messagerie.service.ServerConnection;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.io.IOException;
import java.util.List;

public class ChatController {

    @FXML private ListView<UserDTO> lvMembers;
    @FXML private VBox vboxMessages;
    @FXML private ScrollPane scrollPane;
    @FXML private TextField tfMessage;
    @FXML private Button btnSend;
    @FXML private Label lblCurrentUser;
    @FXML private Label lblSelectedContact;
    @FXML private Label lblConnectionStatus;

    private ServerConnection connection;
    private ClientSession session;
    private UserDTO selectedContact;

    @FXML
    private void initialize() {
        session    = ClientSession.getInstance();
        connection = session.getConnection();

        lblCurrentUser.setText(session.getUsername() + " [" + session.getRole() + "]");
        lblConnectionStatus.setText("● Connecté");
        lblConnectionStatus.setStyle("-fx-text-fill: #27ae60;");

        lvMembers.setCellFactory(lv -> new MemberCell());
        lvMembers.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null && !newVal.getUsername().equals(session.getUsername())) {
                selectedContact = newVal;
                lblSelectedContact.setText("Conversation avec : " + newVal.getUsername());
                vboxMessages.getChildren().clear();
                loadHistory(newVal.getUsername());
            }
        });

        connection.connect(this::handlePacket, this::onDisconnect);
        refreshMembers();
    }

    private void handlePacket(Packet packet) {
        Platform.runLater(() -> {
            switch (packet.getType()) {
                case RECEIVE_MESSAGE       -> handleIncomingMessage(packet);
                case MEMBERS_LIST          -> handleMembersList(packet);
                case HISTORY_RESPONSE      -> handleHistory(packet);
                case MEMBER_STATUS_CHANGED -> handleStatusChange(packet);
                case SERVER_SHUTDOWN -> {
                    lblConnectionStatus.setText("● Serveur arrêté");
                    lblConnectionStatus.setStyle("-fx-text-fill: #e74c3c;");
                    showAlert("Serveur déconnecté", "Le serveur a été arrêté.");
                }
                case ERROR -> showAlert("Erreur", packet.getContent());
                default -> {}
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void handleMembersList(Packet packet) {
        List<UserDTO> members = (List<UserDTO>) packet.getData();
        lvMembers.getItems().setAll(members);
    }

    @SuppressWarnings("unchecked")
    private void handleHistory(Packet packet) {
        List<MessageDTO> history = (List<MessageDTO>) packet.getData();
        vboxMessages.getChildren().clear();
        for (MessageDTO msg : history) {
            addMessageBubble(
                    msg.getSenderUsername(),
                    msg.getContenu(),
                    msg.getSenderUsername().equals(session.getUsername()),
                    msg.getDateEnvoi() != null ? msg.getDateEnvoi() : ""
            );
        }
        scrollToBottom();
    }

    private void handleIncomingMessage(Packet packet) {
        MessageDTO dto = (MessageDTO) packet.getData();
        if (dto == null) return;
        String sender  = packet.getSenderUsername();
        String receiver = packet.getReceiverUsername();
        boolean isMine = sender.equals(session.getUsername());
        String contactUsername = isMine ? receiver : sender;
        if (selectedContact != null && contactUsername.equals(selectedContact.getUsername())) {
            addMessageBubble(sender, packet.getContent(), isMine,
                    dto.getDateEnvoi() != null ? dto.getDateEnvoi() : "");
            scrollToBottom();
        }
    }

    private void handleStatusChange(Packet packet) {
        String username = packet.getSenderUsername();
        String status   = packet.getContent();
        lvMembers.getItems().stream()
                .filter(u -> u.getUsername().equals(username))
                .forEach(u -> {
                    u.setStatus(status);
                    lvMembers.refresh();
                });
    }

    @FXML
    private void onSendMessage() {
        if (selectedContact == null) {
            showAlert("Aucun contact", "Sélectionnez un contact.");
            return;
        }
        String text = tfMessage.getText().trim();
        if (text.isEmpty()) return;
        if (text.length() > 1000) {
            showAlert("Message trop long", "Max 1000 caractères.");
            return;
        }
        try {
            Packet p = new Packet(Packet.Type.SEND_MESSAGE);
            p.setSenderUsername(session.getUsername());
            p.setReceiverUsername(selectedContact.getUsername());
            p.setContent(text);
            connection.send(p);
            tfMessage.clear();
        } catch (IOException e) {
            showAlert("Erreur réseau", e.getMessage());
        }
    }

    @FXML
    private void onMessageKeyPressed(javafx.scene.input.KeyEvent event) {
        if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
            onSendMessage();
        }
    }

    @FXML
    private void onRefreshMembers() {
        refreshMembers();
    }

    private void refreshMembers() {
        try {
            connection.send(new Packet(Packet.Type.GET_MEMBERS));
        } catch (IOException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    private void loadHistory(String contactUsername) {
        try {
            Packet p = new Packet(Packet.Type.GET_HISTORY);
            p.setSenderUsername(session.getUsername());
            p.setReceiverUsername(contactUsername);
            connection.send(p);
        } catch (IOException e) {
            showAlert("Erreur", e.getMessage());
        }
    }

    @FXML
    private void onLogout() {
        try {
            Packet p = new Packet(Packet.Type.LOGOUT);
            p.setSenderUsername(session.getUsername());
            connection.send(p);
        } catch (IOException ignored) {}
        connection.disconnect();
        session.clear();
        MainApp.showLogin();
    }

    private void onDisconnect() {
        Platform.runLater(() -> {
            lblConnectionStatus.setText("● Déconnecté (RG10)");
            lblConnectionStatus.setStyle("-fx-text-fill: #e74c3c;");
            showAlert("Connexion perdue", "La connexion au serveur a été perdue.");
        });
    }

    private void addMessageBubble(String sender, String content, boolean isMine, String time) {
        HBox row = new HBox();
        row.setPadding(new Insets(4, 12, 4, 12));
        row.setAlignment(isMine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox bubble = new VBox(2);
        bubble.setMaxWidth(420);
        bubble.setPadding(new Insets(8, 12, 8, 12));
        bubble.setStyle(isMine
                ? "-fx-background-color: #3498db; -fx-background-radius: 12 2 12 12;"
                : "-fx-background-color: #ecf0f1; -fx-background-radius: 2 12 12 12;");

        if (!isMine) {
            Label senderLabel = new Label(sender);
            senderLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
            bubble.getChildren().add(senderLabel);
        }

        Text msgText = new Text(content);
        msgText.setWrappingWidth(400);
        msgText.setFill(isMine ? Color.WHITE : Color.valueOf("#2c3e50"));
        msgText.setStyle("-fx-font-size: 13px;");
        bubble.getChildren().add(msgText);

        Label timeLabel = new Label(time);
        timeLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: "
                + (isMine ? "#bde0ff" : "#95a5a6") + ";");
        timeLabel.setAlignment(Pos.BOTTOM_RIGHT);
        bubble.getChildren().add(timeLabel);

        row.getChildren().add(bubble);
        vboxMessages.getChildren().add(row);
    }

    private void scrollToBottom() {
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    static class MemberCell extends ListCell<UserDTO> {
        @Override
        protected void updateItem(UserDTO user, boolean empty) {
            super.updateItem(user, empty);
            if (empty || user == null) {
                setText(null);
                setGraphic(null);
            } else {
                HBox box = new HBox(8);
                box.setAlignment(Pos.CENTER_LEFT);

                Label dot = new Label("●");
                dot.setStyle("ONLINE".equals(user.getStatus())
                        ? "-fx-text-fill: #27ae60; -fx-font-size: 10px;"
                        : "-fx-text-fill: #bdc3c7; -fx-font-size: 10px;");

                VBox info = new VBox(1);
                Label name = new Label(user.getUsername());
                name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
                Label role = new Label(user.getRole());
                role.setStyle("-fx-font-size: 10px; -fx-text-fill: #7f8c8d;");
                info.getChildren().addAll(name, role);

                box.getChildren().addAll(dot, info);
                setGraphic(box);
                setText(null);
            }
        }
    }
}