package fils.service;

import fils.model.Profile;
import fils.repository.ProfileRepository;

public class ProfileService {

    private final ProfileRepository repo = new ProfileRepository();

    public Profile getProfile(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("ID utilisateur invalide.");
        }

        return repo.findByUserId(userId)
                .orElse(new Profile(userId, "", "", null));
    }

    public void updateProfile(Profile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("Profil invalide.");
        }

        if (profile.getUserId() <= 0) {
            throw new IllegalArgumentException("ID utilisateur invalide.");
        }

        repo.update(profile);
    }
}