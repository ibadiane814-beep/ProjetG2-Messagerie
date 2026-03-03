package com.messagerie.service;

import com.messagerie.protocol.Packet;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class ServerConnection {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread listenerThread;
    private Consumer<Packet> onPacketReceived;
    private Runnable onDisconnected;

    public void connect(Consumer<Packet> onPacketReceived, Runnable onDisconnected) {
        this.onPacketReceived = onPacketReceived;
        this.onDisconnected   = onDisconnected;

        if (isConnected()) return;

        try {
            socket = new Socket(HOST, PORT);
            out    = new ObjectOutputStream(socket.getOutputStream());
            in     = new ObjectInputStream(socket.getInputStream());
            listenerThread = new Thread(this::listen);
            listenerThread.setDaemon(true);
            listenerThread.start();
        } catch (IOException e) {
            if (onDisconnected != null) onDisconnected.run();
        }
    }

    public void connectFresh(Consumer<Packet> onPacketReceived, Runnable onDisconnected) throws IOException {
        this.onPacketReceived = onPacketReceived;
        this.onDisconnected   = onDisconnected;
        socket = new Socket(HOST, PORT);
        out    = new ObjectOutputStream(socket.getOutputStream());
        in     = new ObjectInputStream(socket.getInputStream());
        listenerThread = new Thread(this::listen);
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    private void listen() {
        try {
            Packet packet;
            while ((packet = (Packet) in.readObject()) != null) {
                if (onPacketReceived != null) {
                    onPacketReceived.accept(packet);
                }
            }
        } catch (Exception e) {
            if (onDisconnected != null) onDisconnected.run();
        }
    }

    public void send(Packet packet) throws IOException {
        if (out == null) throw new IOException("Non connecté au serveur.");
        out.writeObject(packet);
        out.flush();
        out.reset();
    }

    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}