package com.placementquiz;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class DB {
    private static final String URL = "jdbc:mysql://localhost:3306/online_quiz";
    private static final String USER = "root";
    private static final String PASSWORD = "change_me";
    private DB() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
