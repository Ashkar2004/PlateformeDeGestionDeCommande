package fils.service;

import fils.model.Topic;
import fils.repository.TopicRepository;

import java.util.List;

public class TopicService {

    private final TopicRepository repo = new TopicRepository();

    public int createTopic(Topic topic) {
        if (topic == null) {
            throw new IllegalArgumentException("Sujet invalide.");
        }

        if (topic.getTitleEn() == null || topic.getTitleEn().isBlank()) {
            throw new IllegalArgumentException("Le titre EN est obligatoire.");
        }

        if (topic.getTitleFr() == null || topic.getTitleFr().isBlank()) {
            throw new IllegalArgumentException("Le titre FR est obligatoire.");
        }

        if (topic.getTitleRo() == null || topic.getTitleRo().isBlank()) {
            throw new IllegalArgumentException("Le titre RO est obligatoire.");
        }

        if (topic.getDescription() == null || topic.getDescription().isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire.");
        }

        return repo.save(topic);
    }

    public List<Topic> getAllTopics() {
        return repo.findAll();
    }

    public List<Topic> getOpenTopics() {
        return repo.findOpenTopics();
    }

    public List<Topic> getPendingTopics() {
        return repo.findPendingTopics();
    }

    public void approveTopic(int topicId) {
        repo.approveTopic(topicId);
    }

    public void rejectTopic(int topicId) {
        repo.rejectTopic(topicId);
    }

    public void assignStudent(int topicId, int studentId) {
        if (topicId <= 0) {
            throw new IllegalArgumentException("ID sujet invalide.");
        }

        if (studentId <= 0) {
            throw new IllegalArgumentException("ID étudiant invalide.");
        }

        repo.assignStudent(topicId, studentId);
    }
}