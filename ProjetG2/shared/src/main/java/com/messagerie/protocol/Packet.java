package com.messagerie.protocol;

import java.io.Serializable;

public class Packet implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        LOGIN, LOGOUT, REGISTER,
        AUTH_SUCCESS, AUTH_FAILURE, REGISTER_SUCCESS, REGISTER_FAILURE,
        SEND_MESSAGE, RECEIVE_MESSAGE,
        GET_MEMBERS, MEMBERS_LIST, MEMBER_STATUS_CHANGED,
        GET_HISTORY, HISTORY_RESPONSE,
        ERROR, SERVER_SHUTDOWN
    }

    private Type type;
    private String senderUsername;
    private String receiverUsername;
    private String content;
    private String role;
    private String timestamp;
    private Object data;

    public Packet() {
        this.timestamp = java.time.LocalDateTime.now().toString();
    }

    public Packet(Type type) {
        this();
        this.type = type;
    }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String s) { this.senderUsername = s; }

    public String getReceiverUsername() { return receiverUsername; }
    public void setReceiverUsername(String r) { this.receiverUsername = r; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    @Override
    public String toString() {
        return "Packet{type=" + type + ", sender=" + senderUsername + "}";
    }
}