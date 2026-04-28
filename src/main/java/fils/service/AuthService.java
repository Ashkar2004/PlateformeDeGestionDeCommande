package fils.service;

import fils.model.User;
import fils.repository.UserRepository;

import java.util.Optional;
import java.util.regex.Pattern;

public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final UserRepository userRepository = new UserRepository();

    public User register(User user) {
        validateRegistration(user);

        if (userRepository.emailExists(user.getEmail())) {
            throw new IllegalArgumentException("Cet email existe déjà.");
        }

        return userRepository.save(user);
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Email et mot de passe sont obligatoires.");
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new IllegalArgumentException("Utilisateur introuvable.");
        }

        User user = optionalUser.get();

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Mot de passe incorrect.");
        }

        return user;
    }

    public void resetPassword(String email, String newPassword) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email obligatoire.");
        }
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 4 caractères.");
        }

        boolean updated = userRepository.updatePassword(email, newPassword);
        if (!updated) {
            throw new IllegalArgumentException("Aucun compte trouvé avec cet email.");
        }
    }

    private void validateRegistration(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Utilisateur invalide.");
        }
        if (user.getFirstName() == null || user.getFirstName().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }
        if (user.getLastName() == null || user.getLastName().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email est obligatoire.");
        }
        if (!EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            throw new IllegalArgumentException("Format d'email invalide.");
        }
        if (user.getPassword() == null || user.getPassword().length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères.");
        }
        if (user.getRole() == null) {
            throw new IllegalArgumentException("Le rôle est obligatoire.");
        }
    }
}