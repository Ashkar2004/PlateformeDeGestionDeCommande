package fils.repository;

import fils.database.DBConnection;
import fils.model.Topic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TopicRepository {

    public void save(Topic topic) {
        String sql = """
                INSERT INTO topics(professor_id, title_en, title_fr, title_ro, description, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, topic.getProfessorId());
            ps.setString(2, topic.getTitleEn());
            ps.setString(3, topic.getTitleFr());
            ps.setString(4, topic.getTitleRo());
            ps.setString(5, topic.getDescription());
            ps.setString(6, topic.getStatus());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du sujet", e);
        }
    }

    public List<Topic> findAll() {
        List<Topic> topics = new ArrayList<>();
        String sql = "SELECT * FROM topics ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                topics.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des sujets", e);
        }

        return topics;
    }

    public List<Topic> findByProfessorId(int professorId) {
        List<Topic> topics = new ArrayList<>();
        String sql = "SELECT * FROM topics WHERE professor_id = ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, professorId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    topics.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des sujets du professeur", e);
        }

        return topics;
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

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new IllegalArgumentException("Le sujet est déjà attribué ou introuvable.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'attribution du sujet", e);
        }
    }

    private Topic mapRow(ResultSet rs) throws SQLException {
        Topic topic = new Topic();
        topic.setId(rs.getInt("id"));
        topic.setProfessorId(rs.getInt("professor_id"));
        topic.setTitleEn(rs.getString("title_en"));
        topic.setTitleFr(rs.getString("title_fr"));
        topic.setTitleRo(rs.getString("title_ro"));
        topic.setDescription(rs.getString("description"));
        topic.setStatus(rs.getString("status"));

        int assignedId = rs.getInt("assigned_student_id");
        if (!rs.wasNull()) {
            topic.setAssignedStudentId(assignedId);
        }

        return topic;
    }
}