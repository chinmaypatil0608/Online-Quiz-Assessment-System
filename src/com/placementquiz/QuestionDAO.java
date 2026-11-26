package com.placementquiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {
    // MySQL selects a different random set on each quiz attempt.
    public List<Question> findRandomBySubject(String subject, int limit) throws SQLException {
        String sql = "SELECT id, subject, difficulty, question_text, option_a, option_b, option_c, option_d, correct_option "
                   + "FROM questions WHERE subject = ? ORDER BY RAND() LIMIT ?";
        List<Question> result = new ArrayList<>();

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, subject);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Question(
                        rs.getInt("id"), rs.getString("subject"), rs.getString("difficulty"),
                        rs.getString("question_text"), rs.getString("option_a"),
                        rs.getString("option_b"), rs.getString("option_c"),
                        rs.getString("option_d"), rs.getString("correct_option").trim().toUpperCase()
                    ));
                }
            }
        }
        return result;
    }
}
