package vn.com.stapimex.server.db;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class H2DatabaseManager {
private final String jdbcUrl;
private final String username;
private final String password;

public H2DatabaseManager(String dbPath, String username, String password, boolean autoServer) throws Exception {
    Path path = Path.of(dbPath);
    if (path.getParent() != null) {
        Files.createDirectories(path.getParent());
    }
    this.username = username;
    this.password = password;
    this.jdbcUrl = "jdbc:h2:file:" + path.toAbsolutePath() + (autoServer ? ";AUTO_SERVER=TRUE" : "");
    initSchema();
}

private void initSchema() throws Exception {
    String ddl;
    try (var in = getClass().getResourceAsStream("/db/schema.sql")) {
        if (in == null) {
            throw new IllegalStateException("Khong tim thay /db/schema.sql");
        }
        ddl = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
        for (String stmt : ddl.split(";")) {
            String trimmed = stmt.trim();
            if (!trimmed.isEmpty()) {
                st.execute(trimmed);
            }
        }
        st.execute("ALTER TABLE IF EXISTS client_hosts ADD COLUMN IF NOT EXISTS os_name VARCHAR(128)");
        st.execute("ALTER TABLE IF EXISTS client_hosts ADD COLUMN IF NOT EXISTS os_version VARCHAR(128)");
        st.execute("ALTER TABLE IF EXISTS client_hosts ADD COLUMN IF NOT EXISTS agent_version VARCHAR(64)");
        st.execute("ALTER TABLE IF EXISTS client_hosts ADD COLUMN IF NOT EXISTS sys_detail CLOB");
        st.execute("ALTER TABLE IF EXISTS client_hosts ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
    }
}

public Connection getConnection() throws SQLException {
    return DriverManager.getConnection(jdbcUrl, username, password);
}

public void upsertHost(String hostKey, String hostname, String ip, String mac,
                       String osName, String osVersion, String agentVersion, String sysDetail) throws SQLException {
    String existingDetail = null;
    if (sysDetail == null) {
        try (Connection conn = getConnection();
             PreparedStatement psSel = conn.prepareStatement("SELECT sys_detail FROM client_hosts WHERE host_key = ?")) {
            psSel.setString(1, hostKey);
            try (ResultSet rs = psSel.executeQuery()) {
                if (rs.next()) {
                    existingDetail = rs.getString(1);
                }
            }
        } catch (SQLException ignored) {
        }
    }
    String finalDetail = (sysDetail != null) ? sysDetail : existingDetail;

    String sql = """
        MERGE INTO client_hosts (
            host_key, hostname, ip_address, mac_address, os_name, os_version, agent_version, status, sys_detail, last_seen, updated_at
        )
        KEY (host_key)
        VALUES (?, ?, ?, ?, ?, ?, ?, 'ONLINE', ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        """;
    try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, hostKey);
        ps.setString(2, hostname);
        ps.setString(3, ip);
        ps.setString(4, mac);
        ps.setString(5, osName);
        ps.setString(6, osVersion);
        ps.setString(7, agentVersion);
        ps.setString(8, finalDetail);
        ps.executeUpdate();
    }
}

public List<String[]> listHosts() throws SQLException {
    List<String[]> rows = new ArrayList<>();
    String sql = """
        SELECT host_key, hostname, ip_address, mac_address, status,
               FORMATDATETIME(last_seen, 'yyyy-MM-dd HH:mm:ss'), COALESCE(sys_detail, '')
        FROM client_hosts
        ORDER BY last_seen DESC
        """;
    try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
        while (rs.next()) {
            rows.add(new String[]{
                rs.getString(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)
            });
        }
    }
    return rows;
}
}