package test.database;

import test.config.ConfigReader;

import java.sql.*;

public class DatabaseManager {

    private Connection connection;

    // ── Connect ───────────────────────────────────────────────────────────────

    public void connect(DBType type) {
        try {
            String url  = buildUrl(type);
            String user = ConfigReader.get(key(type, "user"));
            String pass = ConfigReader.get(key(type, "pass"));
            connection = DriverManager.getConnection(url, user, pass);
            System.out.println("DB connected: " + type);
        } catch (SQLException e) {
            throw new RuntimeException("Kết nối DB thất bại [" + type + "]: " + e.getMessage());
        }
    }

    // ── Query ─────────────────────────────────────────────────────────────────

    public ResultSet query(String sql) {
        try {
            Statement stmt = connection.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY
            );
            System.out.println("Executing query: " + sql);
            return stmt.executeQuery(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Query thất bại: " + e.getMessage());
        }
    }

    // ── Get value ─────────────────────────────────────────────────────────────

    public String getCellValue(ResultSet rs, int rowIndex, String columnName) {
        try {
            rs.absolute(rowIndex);
            String value = rs.getString(columnName);
            return value != null ? value.trim() : "";
        } catch (SQLException e) {
            throw new RuntimeException("Lấy giá trị cột [" + columnName + "] thất bại: " + e.getMessage());
        }
    }

    // ── Disconnect ────────────────────────────────────────────────────────────

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("DB disconnected");
            }
        } catch (SQLException e) {
            System.err.println("Đóng kết nối DB thất bại: " + e.getMessage());
        }
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private String buildUrl(DBType type) {
        String host = ConfigReader.get(key(type, "host"));
        String port = ConfigReader.get(key(type, "port"));
        String name = ConfigReader.get(key(type, "name"));

        switch (type) {
            case ORACLE:    return "jdbc:oracle:thin:@" + host + ":" + port + ":" + name;
            case MYSQL:     return "jdbc:mysql://"      + host + ":" + port + "/" + name;
            case SQLSERVER: return "jdbc:sqlserver://"  + host + ":" + port + ";databaseName=" + name + ";encrypt=false";
            default: throw new RuntimeException("DBType không hợp lệ: " + type);
        }
    }

    private String key(DBType type, String field) {
        return "db." + type.name().toLowerCase() + "." + field;
    }
}
