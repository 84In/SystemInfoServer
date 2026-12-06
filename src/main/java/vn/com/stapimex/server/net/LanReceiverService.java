package vn.com.stapimex.server.net;

import vn.com.stapimex.server.db.H2DatabaseManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static vn.com.stapimex.server.net.HmacPacketSigner.signHmacSha256;

public class LanReceiverService {
    private final int udpPort;
    private final int tcpPort;
    private final String hmacSecret;
    private final H2DatabaseManager db;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private volatile boolean running = false;

    public LanReceiverService(int udpPort, int tcpPort, String hmacSecret, H2DatabaseManager db) {
        this.udpPort = udpPort;
        this.tcpPort = tcpPort;
        this.hmacSecret = hmacSecret;
        this.db = db;
    }

    public void start() {
        running = true;
        pool.submit(this::listenUdp);
    }

    private void listenUdp() {
        byte[] buf = new byte[4096];
        try (DatagramSocket socket = new DatagramSocket(udpPort)) {
            while (running) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);
                String payload = new String(packet.getData(), packet.getOffset(), packet.getLength(), StandardCharsets.UTF_8);
                String senderIp = packet.getAddress().getHostAddress();
                pool.submit(() -> handleBeacon(senderIp, payload));
            }
        } catch (Exception ignored) {
        }
    }

    private void handleBeacon(String senderIp, String payload) {
        try {
            String dataPart = payload;
            int sep = payload.lastIndexOf('|');
            if (sep > 0 && hmacSecret != null && !hmacSecret.isBlank() && !"CHANGE_ME_SECRET_KEY".equals(hmacSecret)) {
                String candidateData = payload.substring(0, sep);
                String sigHex = payload.substring(sep + 1).trim();
                String expectedHex = signHmacSha256(candidateData, hmacSecret);
                if (expectedHex.equalsIgnoreCase(sigHex)) {
                    dataPart = candidateData;
                }
            }

            String hostname = extractField(dataPart, "Hostname:");
            String reportedIp = extractField(dataPart, "IP Address:");
            String mac = extractField(dataPart, "MAC Address:");

            String displayIp = (reportedIp != null && !reportedIp.isBlank()) ? reportedIp : senderIp;
            String hostKey = (hostname != null && !hostname.isBlank()) ? hostname.trim() : displayIp;
            String displayHost = (hostname != null && !hostname.isBlank()) ? hostname.trim() : displayIp;

            db.upsertHost(
                    hostKey,
                    displayHost,
                    displayIp,
                    mac == null ? "" : mac.trim(),
                    "",
                    "",
                    "",
                    dataPart
            );
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static String extractField(String text, String prefix) {
        for (String line : text.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith(prefix)) {
                return trimmed.substring(prefix.length()).trim();
            }
        }
        return null;
    }

    public String pullHostInfo(String ipAddress) throws Exception {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ipAddress, tcpPort), 4000);
            socket.setSoTimeout(4000);
            try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                out.println("GET_SYSINFO");
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                String detail = sb.toString().trim();
                db.upsertHost(ipAddress, ipAddress, ipAddress, "", "", "", "", detail);
                return detail;
            }
        }
    }

    public void stop() {
        running = false;
        pool.shutdownNow();
    }
}