package com.messagerie.service;

/**
 * Singleton — stocke les données de la session utilisateur courant.
 */
public class ClientSession {

    private static ClientSession instance;

    private String username;
    private String role;
    private ServerConnection connection;

    private ClientSession() {}

    public static ClientSession getInstance() {
        if (instance == null) instance = new ClientSession();
        return instance;
    }

    public void clear() {
        username = null;
        role = null;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public ServerConnection getConnection() { return connection; }
    public void setConnection(ServerConnection connection) { this.connection = connection; }

    public boolean isOrganisateur() {
        return "ORGANISATEUR".equalsIgnoreCase(role);
    }
}
