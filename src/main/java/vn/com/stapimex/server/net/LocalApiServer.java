package vn.com.stapimex.server.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import vn.com.stapimex.server.db.H2DatabaseManager;
import vn.com.stapimex.server.net.LanReceiverService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Executors;

public class LocalApiServer {
    private final int port;
    private final H2DatabaseManager db;
    private final LanReceiverService lanService;
    private final Path distDir;
    private HttpServer server;

    public LocalApiServer(int port, H2DatabaseManager db, LanReceiverService lanService, String webDistPath) {
        this.port = port;
        this.db = db;
        this.lanService = lanService;
        this.distDir = Path.of(webDistPath);
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        server.createContext("/api/hosts", this::handleHosts);
        server.createContext("/api/pull", this::handlePull);
        server.createContext("/", this::handleStatic);
        server.start();
    }

    private void handleHosts(HttpExchange exchange) throws IOException {
        try {
            List<String[]> rows = db.listHosts();
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < rows.size(); i++) {
                String[] r = rows.get(i);
                if (i > 0) json.append(',');
                json.append('{')
                        .append("\"hostKey\":").append(toJson(r[0])).append(',')
                        .append("\"hostname\":").append(toJson(r[1])).append(',')
                        .append("\"ip\":").append(toJson(r[2])).append(',')
                        .append("\"mac\":").append(toJson(r[3])).append(',')
                        .append("\"status\":").append(toJson(r[4])).append(',')
                        .append("\"lastSeen\":").append(toJson(r[5])).append(',')
                        .append("\"detail\":").append(toJson(r[6]))
                        .append('}');
            }
            json.append(']');
            sendJson(exchange, 200, json.toString());
        } catch (Exception ex) {
            sendJson(exchange, 500, "{\"error\":" + toJson(ex.getMessage()) + "}");
        }
    }

    private void handlePull(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String ip = "127.0.0.1";
        if (query != null) {
            for (String part : query.split("&")) {
                if (part.startsWith("ip=")) {
                    String val = part.substring(3).trim();
                    if (!val.isEmpty()) ip = val;
                }
            }
        }
        try {
            String detail = lanService.pullHostInfo(ip);
            sendJson(exchange, 200, "{\"ok\":true,\"ip\":" + toJson(ip) + ",\"detail\":" + toJson(detail) + "}");
        } catch (Exception ex) {
            sendJson(exchange, 200, "{\"ok\":false,\"ip\":" + toJson(ip) + ",\"error\":" + toJson(ex.getMessage()) + "}");
        }
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        String reqPath = exchange.getRequestURI().getPath();
        if (reqPath == null || reqPath.equals("/")) {
            reqPath = "/index.html";
        }
        Path candidate = distDir.resolve(reqPath.substring(1)).normalize();
        if (candidate.startsWith(distDir) && Files.exists(candidate) && Files.isRegularFile(candidate)) {
            byte[] bytes = Files.readAllBytes(candidate);
            String mime = guessMime(candidate.toString());
            exchange.getResponseHeaders().set("Content-Type", mime + "; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            return;
        }
        byte[] html = ShadcnDashboardHtml.HTML.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, html.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(html);
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String guessMime(String name) {
        if (name.endsWith(".js")) return "application/javascript";
        if (name.endsWith(".css")) return "text/css";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".json")) return "application/json";
        return "text/html";
    }

    private static String toJson(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 32) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    public void stop() {
        if (server != null) server.stop(0);
    }
}