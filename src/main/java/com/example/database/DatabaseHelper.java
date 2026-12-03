package com.example.database;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.time.LocalDateTime;

public class DatabaseHelper {

    private static final Logger log = LogManager.getLogger(DatabaseHelper.class);
    private static final String DB_URL = "jdbc:sqlite:test-results.db";

    static {
        initDatabase();
    }

    private static void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS test_results (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        test_name   TEXT    NOT NULL,
                        status      TEXT    NOT NULL,
                        duration_ms INTEGER NOT NULL,
                        run_at      TEXT    NOT NULL
                    )
                    """);
            log.info("SQLite database sẵn sàng: test-results.db");

        } catch (SQLException e) {
            log.error("Lỗi khởi tạo database", e);
        }
    }

    public static void saveResult(String testName, String status, long durationMs) {
        String sql = "INSERT INTO test_results (test_name, status, duration_ms, run_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, testName);
            ps.setString(2, status);
            ps.setLong(3, durationMs);
            ps.setString(4, LocalDateTime.now().toString());
            ps.executeUpdate();
            log.debug("Đã lưu: {} | {} | {}ms", testName, status, durationMs);

        } catch (SQLException e) {
            log.error("Lỗi lưu kết quả test", e);
        }
    }

    public static void printSummary() {
        String sql = """
                SELECT status, COUNT(*) as count
                FROM test_results
                WHERE run_at >= datetime('now', '-1 hour')
                GROUP BY status
                """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            log.info("===== KẾT QUẢ TEST (1 giờ gần nhất) =====");
            while (rs.next()) {
                log.info("  {} : {} tests", rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            log.error("Lỗi đọc summary", e);
        }
    }
}
