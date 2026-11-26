package com.placementquiz;
import java.sql.*;
public class AttemptDAO {
    public void save(int studentId,String subject,int score,int total) throws SQLException {
        String sql="INSERT INTO attempts(student_id,subject,score,total_questions) VALUES(?,?,?,?)";
        try(Connection con=DB.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setInt(1,studentId); ps.setString(2,subject); ps.setInt(3,score); ps.setInt(4,total);
            ps.executeUpdate();
        }
    }
}
