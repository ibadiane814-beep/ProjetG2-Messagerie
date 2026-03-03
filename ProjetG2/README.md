# 💬 Messagerie Association G2

Application de messagerie instantanée client-serveur pour associations et événements.

---

## 🏗️ Architecture du projet

```
MessagerieAssociation/
├── pom.xml                          ← POM parent Maven
├── shared/                          ← Module partagé (DTOs, protocole)
│   └── src/main/java/com/messagerie/protocol/
│       ├── Packet.java              ← Objet de transport socket
│       ├── UserDTO.java
│       └── MessageDTO.java
├── server/                          ← Module serveur
│   └── src/main/java/com/messagerie/
│       ├── model/User.java          ← Entité JPA
│       ├── model/Message.java
│       ├── repository/              ← Accès base de données
│       ├── service/                 ← Logique métier
│       ├── server/MainServer.java   ← Point d'entrée serveur
│       ├── server/ClientHandler.java← Thread par client
│       └── util/
│   └── src/main/resources/
│       └── hibernate.cfg.xml        ← ⚙️ Config BDD ici
├── client/                          ← Module client JavaFX
│   └── src/main/java/com/messagerie/
│       ├── MainApp.java
│       ├── controller/
│       └── service/
│   └── src/main/resources/
│       ├── css/style.css
│       └── com/messagerie/views/    ← Fichiers FXML
└── database/
    └── init.sql                     ← Script SQL création BDD
```

---

## ⚙️ Prérequis

- **Java 17+** (ou Java 21)
- **Maven 3.8+**
- **MySQL 8.x** (ou MariaDB)
- **IntelliJ IDEA** (recommandé)

---

## 🚀 Installation et lancement

### 1. Créer la base de données MySQL

```sql
CREATE DATABASE messagerie_db CHARACTER SET utf8mb4;
```
Ou exécutez le script : `database/init.sql`

### 2. Configurer la connexion BDD

Éditez **`server/src/main/resources/hibernate.cfg.xml`** :
```xml
<property name="hibernate.connection.url">
    jdbc:mysql://localhost:3306/messagerie_db?...
</property>
<property name="hibernate.connection.username">votre_user</property>
<property name="hibernate.connection.password">votre_mdp</property>
```

### 3. Compiler le projet

Dans le répertoire racine :
```bash
mvn clean install
```

### 4. Lancer le serveur

```bash
cd server
mvn exec:java -Dexec.mainClass="com.messagerie.server.MainServer"
```
Ou depuis IntelliJ : clic droit sur `MainServer.java` → Run

### 5. Lancer le client (autant de fois que nécessaire)

```bash
cd client
mvn javafx:run
```
Ou depuis IntelliJ : clic droit sur `MainApp.java` → Run

---

## 📋 Règles de gestion implémentées

| Règle | Description | Implémentation |
|-------|-------------|----------------|
| RG1  | Username unique | `UserRepository.existsByUsername()` |
| RG2  | Authentification requise | Vérification `username != null` dans `ClientHandler` |
| RG3  | Connexion unique par user | `MainServer.isConnected()` |
| RG4  | Statut ONLINE/OFFLINE | `AuthService.login/logout()` |
| RG5  | Expéditeur connecté, destinataire existant | `MessageService.sendMessage()` |
| RG6  | Messages en attente livrés à la connexion | `deliverPendingMessages()` |
| RG7  | Message non vide, max 1000 chars | `MessageService.sendMessage()` |
| RG8  | Historique chronologique | `ORDER BY date_envoi ASC` |
| RG9  | Mots de passe hachés BCrypt | `AuthService.register()` |
| RG10 | Erreur réseau client | `onDisconnect()` callback |
| RG11 | Thread par client | `new Thread(handler).start()` |
| RG12 | Journalisation serveur | `ServerLogger` → `server.log` |
| RG13 | Organisateur voit tous les membres | `GET_MEMBERS` handler |

---

## 🔧 Configuration serveur (port)

Par défaut : **port 5000**

Pour modifier : `MainServer.PORT` (serveur) et `ServerConnection.PORT` (client)

---

## 📦 Technologies utilisées

- **Java 17** — langage principal
- **JavaFX 21** — interface graphique client
- **Hibernate 6 / JPA** — persistance ORM
- **MySQL 8** — base de données
- **BCrypt (jbcrypt)** — hachage des mots de passe
- **Sockets Java** — communication temps réel
- **Maven** — gestion de projet multi-modules
