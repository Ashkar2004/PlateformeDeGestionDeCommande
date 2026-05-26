package fils.repository;

import fils.database.DBConnection;
import fils.model.Topic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SkillRepository {

    public int findOrCreateSkill(String skillName) {
        String cleanedName = skillName.trim().toLowerCase();

        Integer existingId = findSkillIdByName(cleanedName);

        if (existingId != null) {
            return existingId;
        }

        String sql = "INSERT INTO skills(name) VALUES (?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cleanedName);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new RuntimeException("Impossible de créer la compétence.");

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la compétence.", e);
        }
    }

    public void attachSkillToTopic(int topicId, int skillId) {
        String sql = "INSERT OR IGNORE INTO topic_skills(topic_id, skill_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, topicId);
            ps.setInt(2, skillId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur association compétence-sujet.", e);
        }
    }

    public void clearStudentSkills(int studentId) {
        String sql = "DELETE FROM student_skills WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur suppression compétences étudiant.", e);
        }
    }

    public void attachSkillToStudent(int studentId, int skillId) {
        String sql = "INSERT OR IGNORE INTO student_skills(student_id, skill_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, skillId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur association compétence-étudiant.", e);
        }
    }

    public List<Topic> findTopicsBySkillName(String skillName) {
        List<Topic> topics = new ArrayList<>();

        String sql = """
                SELECT DISTINCT t.*
                FROM topics t
                JOIN topic_skills ts ON t.id = ts.topic_id
                JOIN skills s ON s.id = ts.skill_id
                WHERE LOWER(s.name) LIKE ?
                AND t.status = 'OPEN'
                ORDER BY t.id DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + skillName.trim().toLowerCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    topics.add(mapRowToTopic(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche compétence.", e);
        }

        return topics;
    }

    public List<Topic> findRecommendedTopicsForStudent(int studentId) {
        List<Topic> topics = new ArrayList<>();

        String sql = """
                SELECT DISTINCT t.*
                FROM topics t
                JOIN topic_skills ts ON t.id = ts.topic_id
                JOIN student_skills ss ON ss.skill_id = ts.skill_id
                WHERE ss.student_id = ?
                AND t.status = 'OPEN'
                ORDER BY t.id DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    topics.add(mapRowToTopic(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur recommandation sujets.", e);
        }

        return topics;
    }

    private Integer findSkillIdByName(String skillName) {
        String sql = "SELECT id FROM skills WHERE name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, skillName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche compétence.", e);
        }
    }

    private Topic mapRowToTopic(ResultSet rs) throws SQLException {
        Topic topic = new Topic();

        topic.setId(rs.getInt("id"));
        topic.setProfessorId(rs.getInt("professor_id"));
        topic.setTitleEn(rs.getString("title_en"));
        topic.setTitleFr(rs.getString("title_fr"));
        topic.setTitleRo(rs.getString("title_ro"));
        topic.setDescription(rs.getString("description"));
        topic.setStatus(rs.getString("status"));

        int assignedStudentId = rs.getInt("assigned_student_id");
        topic.setAssignedStudentId(rs.wasNull() ? null : assignedStudentId);

        return topic;
    }
}