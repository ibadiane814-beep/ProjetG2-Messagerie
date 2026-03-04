package com.messagerie.controller;//Auteur: Ismaila Badiane - Connexion utilisateurpackage com.messagerie.controller;

import com.messagerie.MainApp;
import com.messagerie.protocol.Packet;
import com.messagerie.service.ClientSession;
import com.messagerie.service.ServerConnection;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

public class LoginController {

    @FXML private TextField tfUsername;
    @FXML private PasswordField tfPassword;
    @FXML private Label lblError;
    @FXML private Button btnLogin;
    @FXML private Button btnRegister;

    @FXML
    private void onLogin() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        btnLogin.setDisable(true);
        lblError.setText("Connexion en cours...");
        lblError.setStyle("-fx-text-fill: #a0aec0;");

        new Thread(() -> {
            try {
                ServerConnection connection = new ServerConnection();
                connection.connectFresh(
                        packet -> handlePacket(packet, connection),
                        () -> Platform.runLater(() -> {
                            showError("Connexion perdue (RG10).");
                            btnLogin.setDisable(false);
                        })
                );

                Packet packet = new Packet(Packet.Type.LOGIN);
                packet.setSenderUsername(username);
                packet.setContent(password);
                connection.send(packet);

            } catch (IOException e) {
                Platform.runLater(() -> {
                    showError("Impossible de joindre le serveur : " + e.getMessage());
                    btnLogin.setDisable(false);
                });
            }
        }).start();
    }

    private void handlePacket(Packet packet, ServerConnection connection) {
        Platform.runLater(() -> {
            switch (packet.getType()) {
                case AUTH_SUCCESS -> {
                    ClientSession session = ClientSession.getInstance();
                    session.setUsername(packet.getSenderUsername());
                    session.setRole(packet.getRole());
                    session.setConnection(connection);
                    MainApp.showChat();
                }
                case AUTH_FAILURE -> {
                    showError(packet.getContent());
                    btnLogin.setDisable(false);
                    connection.disconnect();
                }
                default -> {
                    btnLogin.setDisable(false);
                }
            }
        });
    }

    @FXML
    private void onRegister() {
        MainApp.showRegister();
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setStyle("-fx-text-fill: #e74c3c;");
    }
}