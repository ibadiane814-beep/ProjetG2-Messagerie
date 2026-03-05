package com.messagerie.controller;

import com.messagerie.MainApp;
import com.messagerie.protocol.Packet;
import com.messagerie.service.ServerConnection;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;


public class RegisterController {

    @FXML private TextField tfUsername;
    @FXML private PasswordField tfPassword;
    @FXML private PasswordField tfConfirmPassword;
    @FXML private ComboBox<String> cbRole;
    @FXML private Label lblStatus;
    @FXML private Button btnRegister;

    private ServerConnection conn;

    @FXML
    private void initialize() {
        cbRole.getItems().addAll("MEMBRE", "BENEVOLE", "ORGANISATEUR");
        cbRole.setValue("MEMBRE");
    }

    @FXML
    private void onRegister() {
        String username = tfUsername.getText().trim();
        String password = tfPassword.getText();
        String confirm  = tfConfirmPassword.getText();
        String role     = cbRole.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Remplissez tous les champs.", false);
            return;
        }
        if (!password.equals(confirm)) {
            showStatus("Les mots de passe ne correspondent pas.", false);
            return;
        }
        if (password.length() < 4) {
            showStatus("Mot de passe trop court (min 4 caractères).", false);
            return;
        }

        btnRegister.setDisable(true);
        showStatus("Inscription en cours...", true);

        new Thread(() -> {
            try {
                conn = new ServerConnection();
                conn.connectFresh(this::handlePacket, () ->
                        Platform.runLater(() -> {
                            // Pour Ne pas des afficher erreur si l'inscription est déjà réussie
                            btnRegister.setDisable(false);
                        })
                );

                Packet p = new Packet(Packet.Type.REGISTER);
                p.setSenderUsername(username);
                p.setContent(password);
                p.setRole(role);
                conn.send(p);

            } catch (IOException e) {
                Platform.runLater(() -> {
                    showStatus("Serveur inaccessible : " + e.getMessage(), false);
                    btnRegister.setDisable(false);
                });
            }
        }).start();
    }

    private void handlePacket(Packet packet) {
        Platform.runLater(() -> {
            switch (packet.getType()) {
                case REGISTER_SUCCESS -> {
                    showStatus(" Inscription réussie ! Vous pouvez vous connecter.", true);
                    btnRegister.setDisable(false);
                    if (conn != null) conn.disconnect();
                }
                case REGISTER_FAILURE -> {
                    showStatus("❌ " + packet.getContent(), false);
                    btnRegister.setDisable(false);
                    if (conn != null) conn.disconnect();
                }
                default -> btnRegister.setDisable(false);
            }
        });
    }

    @FXML
    private void onBackToLogin() {
        MainApp.showLogin();
    }
    //
    private void showStatus(String msg, boolean success) {
        lblStatus.setText(msg);
        lblStatus.setStyle(success
                ? "-fx-text-fill: #27ae60;"
                : "-fx-text-fill: #e74c3c;");
    }
}
