package fils.repository;

import fils.database.DBConnection;
import fils.model.Application;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApplicationRepository {

    public void apply(Application app) {
        String sql = """
            INSERT INTO applications(student_id, topic_id, status)
            VALUES (?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, app.getStudentId());
            ps.setInt(2, app.getTopicId());
            ps.setString(3, app.getStatus());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Déjà postulé ou erreur DB");
        }
    }

    public List<Application> findByTopic(int topicId) {
        List<Application> list = new ArrayList<>();

        String sql = "SELECT * FROM applications WHERE topic_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, topicId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application a = new Application();
                    a.setId(rs.getInt("id"));
                    a.setStudentId(rs.getInt("student_id"));
                    a.setTopicId(rs.getInt("topic_id"));
                    a.setStatus(rs.getString("status"));

                    list.add(a);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des candidatures.", e);
        }

        return list;
    }
}