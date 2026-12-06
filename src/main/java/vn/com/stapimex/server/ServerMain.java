package vn.com.stapimex.server;

import vn.com.stapimex.server.config.ServerConfig;
import vn.com.stapimex.server.db.H2DatabaseManager;
import vn.com.stapimex.server.net.LanReceiverService;
import vn.com.stapimex.server.ui.ServerSwingFrame;
import vn.com.stapimex.server.web.LocalApiServer;

import javax.swing.*;
import java.nio.file.Path;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        ServerConfig config = new ServerConfig(Path.of("config/server.properties"));
        H2DatabaseManager db = new H2DatabaseManager(
                config.getDbPath(),
                config.getDbUsername(),
                config.getDbPassword(),
                config.isDbAutoServer()
        );

        LanReceiverService lanService = new LanReceiverService(
                config.getUdpPort(),
                config.getTcpPort(),
                config.getHmacSecret(),
                db
        );
        lanService.start();

        LocalApiServer apiServer = new LocalApiServer(
                config.getHttpPort(),
                db,
                lanService,
                config.getWebDistPath()
        );
        apiServer.start();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new ServerSwingFrame(db, lanService, config.getHttpPort()).setVisible(true);
        });
    }
}