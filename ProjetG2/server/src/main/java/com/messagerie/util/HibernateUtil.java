package com.messagerie.util;

import com.messagerie.model.Message;
import com.messagerie.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration config = new Configuration();
                config.configure("hibernate.cfg.xml");
                config.addAnnotatedClass(User.class);
                config.addAnnotatedClass(Message.class);
                sessionFactory = config.buildSessionFactory();
            } catch (Exception e) {
                throw new RuntimeException("Erreur initialisation Hibernate : " + e.getMessage(), e);
            }
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
