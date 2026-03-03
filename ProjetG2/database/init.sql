-- ============================================================
-- Messagerie Association G2 — Script SQL
-- ============================================================
-- Créer la base de données
CREATE DATABASE IF NOT EXISTS messagerie_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE messagerie_db;

-- ─── Table users ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password       VARCHAR(255) NOT NULL,
    role           ENUM('ORGANISATEUR','MEMBRE','BENEVOLE') NOT NULL DEFAULT 'MEMBRE',
    status         ENUM('ONLINE','OFFLINE') NOT NULL DEFAULT 'OFFLINE',
    date_creation  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_status   (status)
) ENGINE=InnoDB;

-- ─── Table messages ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS messages (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id   BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    contenu     VARCHAR(1000) NOT NULL,
    date_envoi  DATETIME DEFAULT CURRENT_TIMESTAMP,
    statut      ENUM('ENVOYE','RECU','LU') NOT NULL DEFAULT 'ENVOYE',
    FOREIGN KEY (sender_id)   REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sender   (sender_id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_date     (date_envoi)
) ENGINE=InnoDB;

-- ─── Données de test ─────────────────────────────────────────
-- (Mots de passe : 'password123' haché avec BCrypt)
-- IMPORTANT : En production, utilisez le formulaire d'inscription
-- pour créer les comptes avec hachage automatique.
-- Exemple d'un admin (mot de passe = admin123)
-- INSERT INTO users (username, password, role) VALUES
--   ('admin', '$2a$10$...haché...', 'ORGANISATEUR');
