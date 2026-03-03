package com.messagerie.protocol;

import java.io.Serializable;

public class MessageDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String senderUsername;
    private String receiverUsername;
    private String contenu;
    private String dateEnvoi;
    private String statut;

    public MessageDTO() {}

    public MessageDTO(String senderUsername, String receiverUsername, String contenu) {
        this.senderUsername = senderUsername;
        this.receiverUsername = receiverUsername;
        this.contenu = contenu;
        this.statut = "ENVOYE";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String s) { this.senderUsername = s; }

    public String getReceiverUsername() { return receiverUsername; }
    public void setReceiverUsername(String r) { this.receiverUsername = r; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(String dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}