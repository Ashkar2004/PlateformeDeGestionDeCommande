package fils.service;

import fils.model.Application;
import fils.repository.ApplicationRepository;

import java.util.List;

public class ApplicationService {

    private final ApplicationRepository repo = new ApplicationRepository();

    public void apply(int studentId, int topicId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("ID étudiant invalide.");
        }

        if (topicId <= 0) {
            throw new IllegalArgumentException("ID sujet invalide.");
        }

        Application application = new Application(studentId, topicId);
        repo.apply(application);
    }

    public List<Application> getApplicationsForTopic(int topicId) {
        if (topicId <= 0) {
            throw new IllegalArgumentException("ID sujet invalide.");
        }

        return repo.findByTopic(topicId);
    }
}