package com.messagerie.protocol;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String role;
    private String status;
    private String dateCreation;

    public UserDTO() {}

    public UserDTO(Long id, String username, String role, String status, String dateCreation) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.status = status;
        this.dateCreation = dateCreation;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }

    @Override
    public String toString() {
        return username + " [" + role + "] - " + status;
    }
}