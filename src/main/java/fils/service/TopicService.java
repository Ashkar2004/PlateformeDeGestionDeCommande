package fils.service;

import fils.model.Topic;
import fils.repository.TopicRepository;

import java.util.List;

public class TopicService {

    private final TopicRepository repo = new TopicRepository();

    public void createTopic(Topic topic) {
        if (topic == null) {
            throw new IllegalArgumentException("Sujet invalide.");
        }

        if (topic.getTitleEn() == null || topic.getTitleEn().isBlank()) {
            throw new IllegalArgumentException("Le titre en anglais est obligatoire.");
        }

        if (topic.getTitleFr() == null || topic.getTitleFr().isBlank()) {
            throw new IllegalArgumentException("Le titre en français est obligatoire.");
        }

        if (topic.getTitleRo() == null || topic.getTitleRo().isBlank()) {
            throw new IllegalArgumentException("Le titre en roumain est obligatoire.");
        }

        if (topic.getDescription() == null || topic.getDescription().isBlank()) {
            throw new IllegalArgumentException("La description est obligatoire.");
        }

        repo.save(topic);
    }

    public List<Topic> getAllTopics() {
        return repo.findAll();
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