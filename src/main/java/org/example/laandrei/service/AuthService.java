package org.example.laandrei.service;

import org.example.laandrei.model.User;
import org.example.laandrei.repository.UserRepository;

import java.util.Optional;

/**
 * Service pentru autentificare și gestionare sesiune utilizator.
 * SEPARARE MVC: Logică de business NU e în controller!
 */
public class AuthService {

    private final UserRepository userRepository;
    private User currentUser;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Autentifică utilizatorul cu username și password.
     * Returnează true dacă autentificarea a reușit.
     */
    public boolean login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsernameAndPassword(username, password);
        if (userOpt.isPresent()) {
            this.currentUser = userOpt.get();
            return true;
        }
        return false;
    }

    /**
     * Delogare utilizator curent.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Returnează utilizatorul autentificat curent.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Verifică dacă există un utilizator autentificat.
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    /**
     * Verifică dacă utilizatorul curent are un anumit rol.
     */
    public boolean hasRole(org.example.laandrei.model.Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    /**
     * Înregistrează un utilizator nou (folosit de Manager pentru adăugare ospătari).
     */
    public void registerUser(String username, String password, String fullName, org.example.laandrei.model.Role role) {
        // Verifică dacă username-ul există deja
        Optional<User> existing = userRepository.findByUsername(username);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Username-ul există deja!");
        }

        User newUser = new User(username, password, fullName, role);
        userRepository.save(newUser);
    }
}

