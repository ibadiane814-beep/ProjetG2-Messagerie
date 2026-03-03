package com.messagerie.service;

import com.messagerie.model.Message;
import com.messagerie.model.User;
import com.messagerie.repository.MessageRepository;
import com.messagerie.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service de messagerie — RG5, RG6, RG7, RG8.
 */
public class MessageService {

    private final MessageRepository messageRepository = new MessageRepository();
    private final UserRepository userRepository = new UserRepository();

    /**
     * Enregistre un message en base (RG5, RG7).
     */
    public Message sendMessage(String senderUsername, String receiverUsername, String contenu) throws Exception {
        // RG7 : contenu non vide et max 1000 caractères
        if (contenu == null || contenu.isBlank()) {
            throw new Exception("Le message ne peut pas être vide.");
        }
        if (contenu.length() > 1000) {
            throw new Exception("Le message dépasse 1000 caractères.");
        }
        // RG5 : destinataire doit exister
        Optional<User> senderOpt = userRepository.findByUsername(senderUsername);
        Optional<User> receiverOpt = userRepository.findByUsername(receiverUsername);
        if (senderOpt.isEmpty()) throw new Exception("Expéditeur introuvable.");
        if (receiverOpt.isEmpty()) throw new Exception("Destinataire introuvable.");

        Message msg = new Message(senderOpt.get(), receiverOpt.get(), contenu);
        return messageRepository.save(msg);
    }

    /**
     * Historique entre deux utilisateurs (RG8 — ordre chronologique).
     */
    public List<Message> getConversation(String user1, String user2) {
        return messageRepository.findConversation(user1, user2);
    }

    /**
     * Messages en attente à livrer lors de la connexion (RG6).
     */
    public List<Message> getPendingMessages(String username) {
        return messageRepository.findPendingMessages(username);
    }

    public void markAsReceived(Long messageId) {
        messageRepository.updateStatut(messageId, Message.Statut.RECU);
    }

    public void markAsRead(Long messageId) {
        messageRepository.updateStatut(messageId, Message.Statut.LU);
    }
}
