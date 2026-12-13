package com.studentid.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — Singleton class for managing MySQL database connections.
 *
 * Usage:
 *   Connection conn = DBConnection.getInstance().getConnection();
 *
 * Configuration: Update DB_URL, DB_USER, DB_PASSWORD as needed.
 */
public class DBConnection {

    // ── Connection parameters ─────────────────────────────────────────────────
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/student_id_system"
                                            + "?useSSL=false&allowPublicKeyRetrieval=true"
                                            + "&serverTimezone=UTC&useUnicode=true"
                                            + "&characterEncoding=UTF-8";
    private static final String DB_USER     = "root";       // ← change to your MySQL username
    private static final String DB_PASSWORD = "Dinesh@1802";       // ← change to your MySQL password

    // ── Singleton instance ────────────────────────────────────────────────────
    private static DBConnection instance;
    private Connection connection;

    /** Private constructor — loads the JDBC driver and opens a connection. */
    private DBConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("[DBConnection] Connected to MySQL successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DBConnection] MySQL JDBC Driver not found: " + e.getMessage());
            throw new RuntimeException("MySQL JDBC Driver not found.", e);
        } catch (SQLException e) {
            System.err.println("[DBConnection] Connection failed: " + e.getMessage());
            throw new RuntimeException("Failed to connect to MySQL database.", e);
        }
    }

    /**
     * Returns the singleton DBConnection instance.
     * Re-creates connection if it has been closed or dropped.
     */
    public static synchronized DBConnection getInstance() {
        try {
            if (instance == null || instance.getConnection() == null
                    || instance.getConnection().isClosed()) {
                instance = new DBConnection();
            }
        } catch (SQLException e) {
            instance = new DBConnection();
        }
        return instance;
    }

    /** Returns the active JDBC connection. */
    public Connection getConnection() {
        return connection;
    }

    /** Closes the connection (call on app shutdown). */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DBConnection] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
        }
    }

    /**
     * Validates admin credentials against the admins table.
     *
     * @param username entered username
     * @param password entered password (plain text — hash in production!)
     * @return true if credentials are valid
     */
    public boolean validateAdmin(String username, String password) {
        String sql = "SELECT COUNT(*) FROM admins WHERE username = ? AND password = ?";
        try (java.sql.PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[DBConnection] validateAdmin error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Returns the next auto-generated student ID (e.g. STU1006).
     */
    public String generateNextStudentId() {
        String sql = "SELECT student_id FROM students ORDER BY student_id DESC LIMIT 1";
        try (java.sql.PreparedStatement ps = connection.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastId = rs.getString("student_id"); // e.g. STU1005
                int num = Integer.parseInt(lastId.replace("STU", ""));
                return "STU" + (num + 1);
            }
        } catch (SQLException | NumberFormatException e) {
            System.err.println("[DBConnection] generateNextStudentId error: " + e.getMessage());
        }
        return "STU1001"; // first student
    }
}

