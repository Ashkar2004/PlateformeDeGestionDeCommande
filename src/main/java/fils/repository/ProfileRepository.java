package fils.repository;

import fils.database.DBConnection;
import fils.model.Profile;

import java.sql.*;
import java.util.Optional;

public class ProfileRepository {

    public Optional<Profile> findByUserId(int userId) {
        String sql = "SELECT * FROM profiles WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Profile profile = new Profile();
                    profile.setId(rs.getInt("id"));
                    profile.setUserId(rs.getInt("user_id"));
                    profile.setBio(rs.getString("bio"));
                    profile.setDepartment(rs.getString("department"));

                    int year = rs.getInt("academic_year");
                    if (rs.wasNull()) {
                        profile.setAcademicYear(null);
                    } else {
                        profile.setAcademicYear(year);
                    }

                    return Optional.of(profile);
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement du profil.", e);
        }
    }

    public void update(Profile profile) {
        String sql = """
                UPDATE profiles
                SET bio = ?, department = ?, academic_year = ?
                WHERE user_id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, profile.getBio());
            ps.setString(2, profile.getDepartment());

            if (profile.getAcademicYear() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, profile.getAcademicYear());
            }

            ps.setInt(4, profile.getUserId());

            int updatedRows = ps.executeUpdate();

            if (updatedRows == 0) {
                create(profile);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la modification du profil.", e);
        }
    }

    private void create(Profile profile) throws SQLException {
        String sql = """
                INSERT INTO profiles(user_id, bio, department, academic_year)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, profile.getUserId());
            ps.setString(2, profile.getBio());
            ps.setString(3, profile.getDepartment());

            if (profile.getAcademicYear() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, profile.getAcademicYear());
            }

            ps.executeUpdate();
        }
    }
}