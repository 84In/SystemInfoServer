package vn.com.stapimex.server.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ServerConfig {
    private final Properties props = new Properties();

    public ServerConfig(Path externalConfigPath) {
        try (InputStream in = getClass().getResourceAsStream("/application-default.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {
        }

        if (externalConfigPath != null && Files.exists(externalConfigPath)) {
            try (InputStream in = Files.newInputStream(externalConfigPath)) {
                props.load(in);
            } catch (Exception ignored) {
            }
        }

        String envSecret = System.getenv("SYSMONITOR_HMAC_SECRET");
        if (envSecret != null && !envSecret.isBlank()) {
            props.setProperty("security.hmac.secret", envSecret.trim());
        }
    }

    public int getUdpPort() {
        return Integer.parseInt(props.getProperty("server.discovery.udp.port", "5001").trim());
    }

    public int getTcpPort() {
        return Integer.parseInt(props.getProperty("server.info.tcp.port", "5002").trim());
    }

    public int getHttpPort() {
        return Integer.parseInt(props.getProperty("ui.http.port", "8088").trim());
    }

    public String getHmacSecret() {
        return props.getProperty("security.hmac.secret", "CHANGE_ME_SECRET_KEY").trim();
    }

    public String getDbPath() {
        return props.getProperty("db.path", "./data/sysmonitor").trim();
    }

    public String getDbUsername() {
        return props.getProperty("db.username", "sa").trim();
    }

    public String getDbPassword() {
        return props.getProperty("db.password", "");
    }

    public boolean isDbAutoServer() {
        return Boolean.parseBoolean(props.getProperty("db.auto.server", "true").trim());
    }
    public String getWebDistPath() {
        return props.getProperty("ui.web.dist", "./ui-shadcn/dist").trim();
    }

    public String webDistPath() {
        return props.getProperty("ui.web.dist", "./ui-shadcn/dist").trim();
    }
}