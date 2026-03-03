package com.messagerie.service;

import com.messagerie.model.User;
import com.messagerie.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository = new UserRepository();

    public User register(String username, String plainPassword, String roleStr) throws Exception {
        if (userRepository.existsByUsername(username)) {
            throw new Exception("Nom d'utilisateur déjà pris : " + username);
        }
        User.Role role;
        try {
            role = User.Role.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new Exception("Rôle invalide : " + roleStr);
        }
        String hashedPwd = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        User user = new User(username, hashedPwd, role);
        return userRepository.save(user);
    }

    public User login(String username, String plainPassword) throws Exception {
        Optional<User> optUser = userRepository.findByUsername(username);
        if (optUser.isEmpty()) {
            throw new Exception("Utilisateur introuvable.");
        }
        User user = optUser.get();

        String storedPassword = user.getPassword();
        boolean valid = false;

        // Essai 1 : vérification BCrypt
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) {
            try {
                valid = BCrypt.checkpw(plainPassword, storedPassword);
            } catch (Exception e) {
                valid = false;
            }
        }

        // Essai 2 : comparaison directe (mot de passe non haché)
        if (!valid) {
            valid = plainPassword.equals(storedPassword);
        }

        if (!valid) {
            throw new Exception("Mot de passe incorrect.");
        }

        userRepository.updateStatus(username, User.Status.ONLINE);
        user.setStatus(User.Status.ONLINE);
        return user;
    }

    public void logout(String username) {
        userRepository.updateStatus(username, User.Status.OFFLINE);
    }
}