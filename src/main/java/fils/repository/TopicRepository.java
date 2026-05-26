package fils.repository;

import fils.database.DBConnection;
import fils.model.Topic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TopicRepository {

    public int save(Topic topic) {
        String sql = """
                INSERT INTO topics(professor_id, title_en, title_fr, title_ro, description, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, topic.getProfessorId());
            ps.setString(2, topic.getTitleEn());
            ps.setString(3, topic.getTitleFr());
            ps.setString(4, topic.getTitleRo());
            ps.setString(5, topic.getDescription());
            ps.setString(6, topic.getStatus());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new RuntimeException("Impossible de récupérer l'ID du sujet.");

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du sujet.", e);
        }
    }

    public List<Topic> findAll() {
        return findByStatus(null);
    }

    public List<Topic> findOpenTopics() {
        return findByStatus("OPEN");
    }

    public List<Topic> findPendingTopics() {
        return findByStatus("PENDING");
    }

    private List<Topic> findByStatus(String status) {
        List<Topic> topics = new ArrayList<>();

        String sql = status == null
                ? "SELECT * FROM topics ORDER BY id DESC"
                : "SELECT * FROM topics WHERE status = ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (status != null) {
                ps.setString(1, status);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    topics.add(mapRowToTopic(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des sujets.", e);
        }

        return topics;
    }

    public void approveTopic(int topicId) {
        updateStatus(topicId, "OPEN");
    }

    public void rejectTopic(int topicId) {
        updateStatus(topicId, "REJECTED");
    }

    private void updateStatus(int topicId, String status) {
        String sql = "UPDATE topics SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, topicId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du statut.", e);
        }
    }

    public void assignStudent(int topicId, int studentId) {
        String sql = """
                UPDATE topics
                SET assigned_student_id = ?, status = 'ASSIGNED'
                WHERE id = ? AND status = 'OPEN'
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, topicId);

            int updatedRows = ps.executeUpdate();

            if (updatedRows == 0) {
                throw new IllegalArgumentException("Le sujet est déjà attribué ou non validé par l'admin.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'attribution du sujet.", e);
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