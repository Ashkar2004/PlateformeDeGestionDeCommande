package fils.service;

import fils.model.Topic;
import fils.repository.SkillRepository;

import java.util.List;

public class SkillService {

    private final SkillRepository repo = new SkillRepository();

    public void addSkillsToTopic(int topicId, String skillsText) {
        if (topicId <= 0) {
            throw new IllegalArgumentException("ID sujet invalide.");
        }

        if (skillsText == null || skillsText.isBlank()) {
            return;
        }

        String[] skills = skillsText.split(",");

        for (String skill : skills) {
            if (!skill.isBlank()) {
                int skillId = repo.findOrCreateSkill(skill);
                repo.attachSkillToTopic(topicId, skillId);
            }
        }
    }

    public void updateStudentSkills(int studentId, String skillsText) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("ID étudiant invalide.");
        }

        repo.clearStudentSkills(studentId);

        if (skillsText == null || skillsText.isBlank()) {
            return;
        }

        String[] skills = skillsText.split(",");

        for (String skill : skills) {
            if (!skill.isBlank()) {
                int skillId = repo.findOrCreateSkill(skill);
                repo.attachSkillToStudent(studentId, skillId);
            }
        }
    }

    public List<Topic> searchTopicsBySkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            throw new IllegalArgumentException("Veuillez saisir une compétence.");
        }

        return repo.findTopicsBySkillName(skillName);
    }

    public List<Topic> recommendTopicsForStudent(int studentId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("ID étudiant invalide.");
        }

        return repo.findRecommendedTopicsForStudent(studentId);
    }
}