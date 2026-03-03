package com.messagerie.repository;

import com.messagerie.model.Message;
import com.messagerie.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class MessageRepository {

    public Message save(Message message) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(message);
            tx.commit();
            return message;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /**
     * Récupère l'historique chronologique entre deux utilisateurs (RG8).
     */
    public List<Message> findConversation(String user1, String user2) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Message m WHERE " +
                "(m.sender.username = :u1 AND m.receiver.username = :u2) OR " +
                "(m.sender.username = :u2 AND m.receiver.username = :u1) " +
                "ORDER BY m.dateEnvoi ASC", Message.class)
                .setParameter("u1", user1)
                .setParameter("u2", user2)
                .list();
        }
    }

    /**
     * Messages en attente pour un utilisateur (RG6).
     */
    public List<Message> findPendingMessages(String receiverUsername) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM Message m WHERE m.receiver.username = :receiver AND m.statut = 'ENVOYE' " +
                "ORDER BY m.dateEnvoi ASC", Message.class)
                .setParameter("receiver", receiverUsername)
                .list();
        }
    }

    public void updateStatut(Long messageId, Message.Statut statut) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery(
                "UPDATE Message m SET m.statut = :statut WHERE m.id = :id")
                .setParameter("statut", statut)
                .setParameter("id", messageId)
                .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}
