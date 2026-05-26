package fils.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initializeDatabase() {
        try (Connection connection = DBConnection.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('STUDENT', 'PROFESSOR', 'ADMIN'))
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS profiles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL UNIQUE,
                    bio TEXT,
                    department TEXT,
                    academic_year INTEGER,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS topics (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    professor_id INTEGER NOT NULL,
                    title_en TEXT NOT NULL,
                    title_fr TEXT NOT NULL,
                    title_ro TEXT NOT NULL,
                    description TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK(status IN ('PENDING', 'OPEN', 'ASSIGNED', 'CLOSED', 'REJECTED')),
                    assigned_student_id INTEGER,
                    FOREIGN KEY (professor_id) REFERENCES users(id),
                    FOREIGN KEY (assigned_student_id) REFERENCES users(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS applications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL,
                    topic_id INTEGER NOT NULL,
                    application_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                        CHECK(status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
                    UNIQUE(student_id, topic_id),
                    FOREIGN KEY (student_id) REFERENCES users(id),
                    FOREIGN KEY (topic_id) REFERENCES topics(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS skills (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS student_skills (
                    student_id INTEGER NOT NULL,
                    skill_id INTEGER NOT NULL,
                    PRIMARY KEY (student_id, skill_id),
                    FOREIGN KEY (student_id) REFERENCES users(id),
                    FOREIGN KEY (skill_id) REFERENCES skills(id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS topic_skills (
                    topic_id INTEGER NOT NULL,
                    skill_id INTEGER NOT NULL,
                    PRIMARY KEY (topic_id, skill_id),
                    FOREIGN KEY (topic_id) REFERENCES topics(id),
                    FOREIGN KEY (skill_id) REFERENCES skills(id)
                )
            """);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la base de données", e);
        }
    }
}