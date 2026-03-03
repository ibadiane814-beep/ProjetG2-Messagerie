package com.messagerie.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logger serveur — journalise connexions, déconnexions et envois (RG12).
 */
public class ServerLogger {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static PrintWriter fileWriter;

    static {
        try {
            fileWriter = new PrintWriter(new FileWriter("server.log", true));
        } catch (IOException e) {
            System.err.println("Impossible d'ouvrir server.log : " + e.getMessage());
        }
    }

    public static synchronized void log(String message) {
        String entry = "[" + LocalDateTime.now().format(FMT) + "] " + message;
        System.out.println(entry);
        if (fileWriter != null) {
            fileWriter.println(entry);
            fileWriter.flush();
        }
    }

    public static void logConnect(String username) {
        log("CONNEXION    : " + username);
    }

    public static void logDisconnect(String username) {
        log("DECONNEXION  : " + username);
    }

    public static void logMessage(String from, String to) {
        log("MESSAGE      : " + from + " → " + to);
    }

    public static void logInfo(String info) {
        log("INFO         : " + info);
    }

    public static void logError(String error) {
        log("ERREUR       : " + error);
    }
}
