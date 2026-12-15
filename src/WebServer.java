/*
 * IP Management System (IPMS)
 * Author : Kamran Ilyas
 * Project: Semester project - December 2026
 * License: MIT
 */
import com.sun.net.httpserver.*;
import java.awt.Desktop;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * WebServer.java
 * ------------------------------------------------------------------
 * Serves the professional browser UI (folder: web/) and a small JSON-
 * style API backed by the SAME MySQL database used by the Swing app.
 *
 *   java -cp ".;mysql-connector.jar" WebServer --open
 *
 * Endpoints (form-encoded POST, JSON responses):
 *   POST /api/login              username, password
 *   POST /api/logout             (header X-Token)
 *   GET  /api/records?q=&status= (header X-Token)
 *   POST /api/records            computerName, ipAddress, status
 *   POST /api/records/update     id, computerName, ipAddress, status
 *   POST /api/records/delete     id
 *   GET  /api/ping
 * ------------------------------------------------------------------
 */
public class WebServer {

    static final int PORT = 8080;
    static final Map<String, String> TOKENS = new ConcurrentHashMap<>();
    static Path WEB;

    public static void main(String[] args) throws Exception {
        WEB = Paths.get(System.getProperty("web.dir", "web")).toAbsolutePath().normalize();
        initDatabase();

        HttpServer server = null;
        int port = PORT;
        for (int p = PORT; p < PORT + 20 && server == null; p++) {
            try {
                server = HttpServer.create(new InetSocketAddress(p), 0);
                port = p;
            } catch (BindException busy) {
                System.out.println("[web] port " + p + " is busy, trying next...");
            }
        }
        if (server == null) {
            System.out.println("[web] could not find a free port between " + PORT + " and " + (PORT + 19));
            return;
        }

        server.createContext("/api/", WebServer::handleApi);
        server.createContext("/", WebServer::handleStatic);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println();
        System.out.println("  IP Management System  -  web console");
        System.out.println("  ------------------------------------");
        System.out.println("  URL      : http://localhost:" + port);
        System.out.println("  Login    : admin / 123123");
        System.out.println("  Database : ip_management @ localhost:3306");
        System.out.println("  Stop     : press Ctrl + C");
        System.out.println();

        if (Arrays.asList(args).contains("--open")) {
            openBrowser("http://localhost:" + port);
        }
    }

    // =========================================================
    //  Database bootstrap (so an exhibition run is one click)
    // =========================================================
    static void initDatabase() {
        // 1. Make sure the database itself exists.
        try (Connection s = Database.getServerConnection();
             Statement st = s.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS ip_management");
        } catch (SQLException e) {
            System.out.println("[db] cannot reach MySQL: " + e.getMessage());
            return;
        }

        try (Connection c = Database.getConnection()) {
            System.out.println("[db] connected to " + c.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("[db] connection failed: " + e.getMessage());
            return;
        }

        String[] setup = {
            "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE," +
                "password VARCHAR(120))",
            "CREATE TABLE IF NOT EXISTS records (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "computer_name VARCHAR(100) NOT NULL," +
                "ip_address VARCHAR(45) NOT NULL UNIQUE," +
                "status VARCHAR(50) DEFAULT 'Assigned'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
            "INSERT INTO users (username, password) VALUES ('admin', '123123') " +
                "ON DUPLICATE KEY UPDATE username = username",
            "ALTER TABLE records ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
        };

        for (String sql : setup) {
            try (Statement st = Database.getConnection().createStatement()) {
                st.executeUpdate(sql);
            } catch (SQLException ignored) {
                // already exists / already added - safe to ignore
            }
        }

        // Friendly demo data, only when the table is still empty.
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM records")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String[][] seed = {
                    {"PC-LAB-01", "192.168.1.10", "Assigned"},
                    {"PC-LAB-02", "192.168.1.11", "Assigned"},
                    {"PC-LAB-03", "192.168.1.12", "Free"},
                    {"PC-LAB-04", "192.168.1.13", "Assigned"},
                    {"SERVER-01", "192.168.1.50", "Reserved"},
                    {"PRINTER-01", "192.168.1.60", "Assigned"},
                    {"PC-OFFICE-07", "192.168.2.21", "Free"},
                    {"CCTV-NODE-02", "192.168.2.90", "Reserved"}
                };
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT IGNORE INTO records(computer_name, ip_address, status) VALUES(?,?,?)")) {
                    for (String[] r : seed) {
                        ps.setString(1, r[0]);
                        ps.setString(2, r[1]);
                        ps.setString(3, r[2]);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                System.out.println("[db] sample records inserted");
            }
        } catch (SQLException e) {
            System.out.println("[db] seed skipped: " + e.getMessage());
        }
    }

    // =========================================================
    //  API
    // =========================================================
    static void handleApi(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();
            Map<String, String> body = readForm(ex);

            if (path.equals("/api/ping")) {
                json(ex, 200, "{\"ok\":true,\"db\":" + dbOk() + ",\"version\":\"1.0\"}");
                return;
            }

            if (path.equals("/api/login") && method.equalsIgnoreCase("POST")) {
                String user = trim(body.get("username"));
                String pass = trim(body.get("password"));
                if (validUser(user, pass)) {
                    String token = UUID.randomUUID().toString();
                    TOKENS.put(token, user);
                    json(ex, 200, "{\"ok\":true,\"token\":\"" + token + "\",\"user\":\"" + esc(user) + "\"}");
                } else {
                    json(ex, 401, "{\"ok\":false,\"error\":\"Invalid username or password\"}");
                }
                return;
            }

            String user = auth(ex);
            if (user == null) {
                json(ex, 401, "{\"ok\":false,\"error\":\"Session expired. Please sign in again.\"}");
                return;
            }

            if (path.equals("/api/logout")) {
                TOKENS.remove(ex.getRequestHeaders().getFirst("X-Token"));
                json(ex, 200, "{\"ok\":true}");
                return;
            }

            if (path.equals("/api/records") && method.equalsIgnoreCase("GET")) {
                Map<String, String> q = query(ex.getRequestURI().getRawQuery());
                json(ex, 200, listRecords(q.get("q"), q.get("status")));
                return;
            }

            if (path.equals("/api/records") && method.equalsIgnoreCase("POST")) {
                addRecord(ex, body);
                return;
            }

            if (path.equals("/api/records/update") && method.equalsIgnoreCase("POST")) {
                updateRecord(ex, body);
                return;
            }

            if (path.equals("/api/records/delete") && method.equalsIgnoreCase("POST")) {
                deleteRecord(ex, body);
                return;
            }

            json(ex, 404, "{\"ok\":false,\"error\":\"Unknown endpoint\"}");
        } catch (SQLException e) {
            json(ex, 500, "{\"ok\":false,\"error\":\"" + esc("Database error: " + e.getMessage()) + "\"}");
        } catch (Exception e) {
            json(ex, 500, "{\"ok\":false,\"error\":\"" + esc(String.valueOf(e.getMessage())) + "\"}");
        }
    }

    static String listRecords(String q, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT id, computer_name, ip_address, status, created_at FROM records WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" AND (computer_name LIKE ? OR ip_address LIKE ?)");
            args.add("%" + q.trim() + "%");
            args.add("%" + q.trim() + "%");
        }
        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("all")) {
            sql.append(" AND status = ?");
            args.add(status);
        }
        sql.append(" ORDER BY id ASC");

        StringBuilder out = new StringBuilder("{\"ok\":true,\"items\":[");
        boolean first = true;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setString(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (!first) out.append(',');
                    first = false;
                    Timestamp ts = rs.getTimestamp("created_at");
                    out.append("{\"id\":").append(rs.getInt("id"))
                       .append(",\"computerName\":\"").append(esc(rs.getString("computer_name"))).append('"')
                       .append(",\"ipAddress\":\"").append(esc(rs.getString("ip_address"))).append('"')
                       .append(",\"status\":\"").append(esc(rs.getString("status"))).append('"')
                       .append(",\"createdAt\":\"").append(ts == null ? "" : ts.toLocalDateTime().toString()).append("\"}");
                }
            }
        }
        out.append("]}");
        return out.toString();
    }

    static void addRecord(HttpExchange ex, Map<String, String> b) throws SQLException, IOException {
        String name = trim(b.get("computerName"));
        String ip = trim(b.get("ipAddress"));
        String status = trim(b.getOrDefault("status", "Assigned"));

        String err = validate(name, ip, status);
        if (err != null) { json(ex, 400, "{\"ok\":false,\"error\":\"" + esc(err) + "\"}"); return; }
        if (ipExists(ip, -1)) { json(ex, 409, "{\"ok\":false,\"error\":\"This IP address is already registered.\"}"); return; }

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO records(computer_name, ip_address, status) VALUES(?,?,?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, ip);
            ps.setString(3, status);
            ps.executeUpdate();
            int id = 0;
            try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) id = k.getInt(1); }
            json(ex, 200, "{\"ok\":true,\"id\":" + id + "}");
        }
    }

    static void updateRecord(HttpExchange ex, Map<String, String> b) throws SQLException, IOException {
        int id = parseInt(b.get("id"), -1);
        String name = trim(b.get("computerName"));
        String ip = trim(b.get("ipAddress"));
        String status = trim(b.getOrDefault("status", "Assigned"));

        if (id < 0) { json(ex, 400, "{\"ok\":false,\"error\":\"Missing record id.\"}"); return; }
        String err = validate(name, ip, status);
        if (err != null) { json(ex, 400, "{\"ok\":false,\"error\":\"" + esc(err) + "\"}"); return; }
        if (ipExists(ip, id)) { json(ex, 409, "{\"ok\":false,\"error\":\"This IP address is already registered.\"}"); return; }

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE records SET computer_name=?, ip_address=?, status=? WHERE id=?")) {
            ps.setString(1, name);
            ps.setString(2, ip);
            ps.setString(3, status);
            ps.setInt(4, id);
            int n = ps.executeUpdate();
            if (n == 0) json(ex, 404, "{\"ok\":false,\"error\":\"Record not found.\"}");
            else json(ex, 200, "{\"ok\":true}");
        }
    }

    static void deleteRecord(HttpExchange ex, Map<String, String> b) throws SQLException, IOException {
        int id = parseInt(b.get("id"), -1);
        if (id < 0) { json(ex, 400, "{\"ok\":false,\"error\":\"Missing record id.\"}"); return; }
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM records WHERE id=?")) {
            ps.setInt(1, id);
            int n = ps.executeUpdate();
            if (n == 0) json(ex, 404, "{\"ok\":false,\"error\":\"Record not found.\"}");
            else json(ex, 200, "{\"ok\":true}");
        }
    }

    // =========================================================
    //  Helpers
    // =========================================================
    static boolean ipExists(String ip, int exceptId) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT id FROM records WHERE ip_address=? AND id<>?")) {
            ps.setString(1, ip);
            ps.setInt(2, exceptId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    static String validate(String name, String ip, String status) {
        if (name == null || name.isEmpty()) return "Computer name is required.";
        if (name.length() > 100) return "Computer name is too long (max 100).";
        if (ip == null || ip.isEmpty()) return "IP address is required.";
        if (!ip.matches("^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$"))
            return "Enter a valid IPv4 address, for example 192.168.1.10.";
        if (!status.matches("(?i)assigned|free|reserved")) return "Status must be Assigned, Free or Reserved.";
        return null;
    }

    static boolean validUser(String u, String p) {
        if (u.isEmpty() || p.isEmpty()) return false;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT password FROM users WHERE username=?")) {
            ps.setString(1, u);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return p.equals(rs.getString(1));
            }
        } catch (SQLException e) {
            System.out.println("[db] login check failed: " + e.getMessage());
        }
        return u.equalsIgnoreCase("admin") && p.equals("123123");
    }

    static boolean dbOk() {
        try (Connection c = Database.getConnection()) { return c.isValid(2); }
        catch (SQLException e) { return false; }
    }

    static String auth(HttpExchange ex) {
        String t = ex.getRequestHeaders().getFirst("X-Token");
        return t == null ? null : TOKENS.get(t);
    }

    static Map<String, String> readForm(HttpExchange ex) throws IOException {
        String ct = ex.getRequestHeaders().getFirst("Content-Type");
        Map<String, String> map = new HashMap<>();
        if (ct == null || !ct.contains("application/x-www-form-urlencoded")) return map;
        String raw = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String k = eq < 0 ? pair : pair.substring(0, eq);
            String v = eq < 0 ? "" : pair.substring(eq + 1);
            map.put(URLDecoder.decode(k, StandardCharsets.UTF_8),
                    URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
        return map;
    }

    static Map<String, String> query(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null) return map;
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            if (eq < 0) continue;
            map.put(URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8),
                    URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
        }
        return map;
    }

    static void json(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    static String esc(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch));
                    else b.append(ch);
            }
        }
        return b.toString();
    }

    static String trim(String s) { return s == null ? "" : s.trim(); }

    static int parseInt(String s, int d) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return d; }
    }

    // =========================================================
    //  Static files
    // =========================================================
    static void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) path = "/index.html";

        Path file = WEB.resolve(path.substring(1)).normalize();
        if (!file.startsWith(WEB) || !Files.isRegularFile(file)) {
            byte[] msg = "404 Not Found".getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/plain");
            ex.sendResponseHeaders(404, msg.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(msg); }
            return;
        }

        byte[] data = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", contentType(file.getFileName().toString()));
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

    static String contentType(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".css")) return "text/css; charset=utf-8";
        if (n.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (n.endsWith(".html")) return "text/html; charset=utf-8";
        if (n.endsWith(".svg")) return "image/svg+xml";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".ico")) return "image/x-icon";
        if (n.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }

    static void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI.create(url));
            else new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
        } catch (Exception e) {
            System.out.println("[ui] open this URL manually: " + url);
        }
    }
}
