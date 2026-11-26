package com.placementquiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class StudentDAO {

    // Returns the existing student's ID, or creates the student and returns the new ID.
    public int findOrCreate(String name, String email) throws SQLException {
        String normalizedEmail = email.trim().toLowerCase();

        try (Connection con = DB.getConnection()) {
            String findSql = "SELECT id FROM students WHERE email = ?";
            try (PreparedStatement ps = con.prepareStatement(findSql)) {
                ps.setString(1, normalizedEmail);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }

            // This quiz project does not implement login, so password_hash is a placeholder.
            String insertSql = "INSERT INTO students(name, email, password_hash) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name.trim());
                ps.setString(2, normalizedEmail);
                ps.setString(3, "not-used-in-quiz-project");
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }

        throw new SQLException("Student was saved, but its generated ID could not be retrieved.");
    }
}
