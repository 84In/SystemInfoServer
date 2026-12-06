package vn.com.stapimex.server.ui;

import vn.com.stapimex.server.db.H2DatabaseManager;
import vn.com.stapimex.server.net.LanReceiverService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static vn.com.stapimex.server.ui.ShadcnSwingTheme.*;

public class ServerSwingFrame extends JFrame {
    private final H2DatabaseManager db;
    private final LanReceiverService lanService;

    private final DefaultTableModel tableModel;
    private final JTable hostTable;
    private final JTextField txtTargetIp;
    private final JTextField txtSearch;

    private final JLabel lblTotalHosts = new JLabel("0");
    private final JLabel lblOnlineHosts = new JLabel("0");
    private final JLabel lblSelectedHost = new JLabel("Chưa chọn máy");
    private final JLabel lblDetailSub = new JLabel("Chọn một máy ở bảng bên trái để xem thông số");
    private final JLabel lblStatusFooter = new JLabel("Sẵn sàng · Lắng nghe UDP 5001 & TCP 5002");

    private final JPanel specsGrid = new JPanel(new GridLayout(0, 2, 10, 10));
    private final JTextArea rawLogArea = new JTextArea();

    private List<String[]> cachedRows = new ArrayList<>();
    private List<String[]> filteredRows = new ArrayList<>();
    private String selectedHostKey = null;

    public ServerSwingFrame(H2DatabaseManager db, LanReceiverService lanService, int httpPort) {
        super("SystemInfoServer — Giám sát máy trạm nội bộ");
        this.db = db;
        this.lanService = lanService;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1220, 780);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_APP);
        root.setBorder(new EmptyBorder(18, 20, 14, 20));
        setContentPane(root);

        // 1. TOP HEADER + KPI CARDS
        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout(16, 0));
        headerRow.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("SystemInfoServer");
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(TEXT_PRIMARY);
        JLabel lblSub = new JLabel("Quản lý cấu hình phần cứng & trạng thái trực tuyến mạng LAN (H2 Embedded)");
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setOpaque(false);

        txtTargetIp = new RoundedTextField("127.0.0.1", "IP đích (vd: 192.168.1.10)", 14);
        JButton btnPullIp = new ShadcnButton("Kéo TCP :5002", true);
        JButton btnPullSelected = new ShadcnButton("Cập nhật máy chọn", false);
        JButton btnRefresh = new ShadcnButton("Làm mới", false);

        actionBar.add(txtTargetIp);
        actionBar.add(btnPullIp);
        actionBar.add(btnPullSelected);
        actionBar.add(btnRefresh);

        headerRow.add(titleBox, BorderLayout.WEST);
        headerRow.add(actionBar, BorderLayout.EAST);

        // KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(buildKpiCard("Tổng máy trạm đã ghi nhận", lblTotalHosts, TEXT_PRIMARY));
        kpiRow.add(buildKpiCard("Đang trực tuyến (ONLINE)", lblOnlineHosts, EMERALD_FG));
        lblSelectedHost.setFont(new Font("Segoe UI", Font.BOLD, 16));
        kpiRow.add(buildKpiCard("Máy trạm đang xem", lblSelectedHost, TEXT_PRIMARY));

        topSection.add(headerRow, BorderLayout.NORTH);
        topSection.add(kpiRow, BorderLayout.CENTER);
        root.add(topSection, BorderLayout.NORTH);

        // 2. MAIN CONTENT: 2 CARDS (LEFT TABLE - RIGHT INSPECTOR)
        JPanel mainGrid = new JPanel(new GridBagLayout());
        mainGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Left Card
        RoundedCard leftCard = new RoundedCard(new BorderLayout(0, 0));
        JPanel leftHeader = new JPanel(new BorderLayout(12, 0));
        leftHeader.setOpaque(false);
        leftHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel leftTitleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        leftTitleBox.setOpaque(false);
        JLabel lblTableTitle = new JLabel("Danh sách máy trạm");
        lblTableTitle.setFont(FONT_SECTION);
        lblTableTitle.setForeground(TEXT_PRIMARY);
        JLabel lblTableSub = new JLabel("Nhấp vào từng máy để kiểm tra CPU, RAM, ổ đĩa và log phản hồi");
        lblTableSub.setFont(FONT_SMALL);
        lblTableSub.setForeground(TEXT_MUTED);
        leftTitleBox.add(lblTableTitle);
        leftTitleBox.add(lblTableSub);

        txtSearch = new RoundedTextField("", "Tìm hostname, IP, MAC...", 16);
        leftHeader.add(leftTitleBox, BorderLayout.WEST);
        leftHeader.add(txtSearch, BorderLayout.EAST);

        String[] cols = {"Hostname", "Địa chỉ IP", "MAC Address", "Trạng thái", "Lần cuối"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        hostTable = new JTable(tableModel);
        styleTable(hostTable);
        hostTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        hostTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        hostTable.getColumnModel().getColumn(2).setPreferredWidth(145);
        hostTable.getColumnModel().getColumn(3).setPreferredWidth(95);
        hostTable.getColumnModel().getColumn(4).setPreferredWidth(145);

        JScrollPane tableScroll = new JScrollPane(hostTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(BG_CARD);

        leftCard.add(leftHeader, BorderLayout.NORTH);
        leftCard.add(tableScroll, BorderLayout.CENTER);

        // Right Card
        RoundedCard rightCard = new RoundedCard(new BorderLayout(0, 0));
        JPanel rightHeader = new JPanel(new BorderLayout(10, 0));
        rightHeader.setOpaque(false);
        rightHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel rightTitleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        rightTitleBox.setOpaque(false);
        JLabel lblRightTitle = new JLabel("Chi tiết cấu hình phần cứng");
        lblRightTitle.setFont(FONT_SECTION);
        lblRightTitle.setForeground(TEXT_PRIMARY);
        lblDetailSub.setFont(FONT_SMALL);
        lblDetailSub.setForeground(TEXT_MUTED);
        rightTitleBox.add(lblRightTitle);
        rightTitleBox.add(lblDetailSub);

        JButton btnCopy = new ShadcnButton("Copy log", false);
        btnCopy.setBorder(new EmptyBorder(6, 12, 6, 12));
        rightHeader.add(rightTitleBox, BorderLayout.WEST);
        rightHeader.add(btnCopy, BorderLayout.EAST);

        JPanel rightBody = new JPanel(new BorderLayout(0, 12));
        rightBody.setOpaque(false);
        rightBody.setBorder(new EmptyBorder(14, 16, 16, 16));

        specsGrid.setOpaque(false);
        renderSpecCards(Map.of(
                "Hệ điều hành", "—",
                "Tài khoản", "—",
                "Bộ xử lý (CPU)", "—",
                "Bộ nhớ (RAM)", "—",
                "Ổ đĩa (Disk)", "—",
                "Địa chỉ MAC", "—"
        ));

        JPanel rawWrapper = new JPanel(new BorderLayout(0, 6));
        rawWrapper.setOpaque(false);
        JLabel lblRaw = new JLabel("Gói tin nguyên bản (Beacon / TCP Response)");
        lblRaw.setFont(FONT_SMALL);
        lblRaw.setForeground(TEXT_MUTED);

        rawLogArea.setFont(FONT_MONO);
        rawLogArea.setEditable(false);
        rawLogArea.setLineWrap(true);
        rawLogArea.setWrapStyleWord(true);
        rawLogArea.setBackground(BG_SUBTLE);
        rawLogArea.setForeground(TEXT_PRIMARY);
        rawLogArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        rawLogArea.setText("Chưa có dữ liệu từ Client.");

        JScrollPane rawScroll = new JScrollPane(rawLogArea);
        rawScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        rawWrapper.add(lblRaw, BorderLayout.NORTH);
        rawWrapper.add(rawScroll, BorderLayout.CENTER);

        rightBody.add(specsGrid, BorderLayout.NORTH);
        rightBody.add(rawWrapper, BorderLayout.CENTER);

        rightCard.add(rightHeader, BorderLayout.NORTH);
        rightCard.add(rightBody, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 14);
        mainGrid.add(leftCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainGrid.add(rightCard, gbc);

        root.add(mainGrid, BorderLayout.CENTER);

        // 3. FOOTER STATUS BAR
        lblStatusFooter.setFont(FONT_SMALL);
        lblStatusFooter.setForeground(TEXT_MUTED);
        root.add(lblStatusFooter, BorderLayout.SOUTH);

        // EVENTS
        btnRefresh.addActionListener(e -> reloadFromDbAsync());
        btnPullIp.addActionListener(e -> pullFromIpAsync(txtTargetIp.getText().trim()));
        btnPullSelected.addActionListener(e -> {
            int row = hostTable.getSelectedRow();
            if (row >= 0 && row < filteredRows.size()) {
                pullFromIpAsync(filteredRows.get(row)[2]);
            } else {
                pullFromIpAsync(txtTargetIp.getText().trim());
            }
        });
        btnCopy.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(rawLogArea.getText()), null);
            lblStatusFooter.setText("Đã sao chép nội dung thông số vào clipboard.");
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        hostTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int idx = hostTable.getSelectedRow();
                if (idx >= 0 && idx < filteredRows.size()) {
                    showRowDetail(filteredRows.get(idx));
                }
            }
        });

        reloadFromDbAsync();
        new Timer(5000, e -> reloadFromDbAsync()).start();
    }

    private JPanel buildKpiCard(String title, JLabel valueLabel, Color valueColor) {
        RoundedCard card = new RoundedCard(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SMALL);
        lblTitle.setForeground(TEXT_MUTED);

        if (valueLabel.getFont() == null || valueLabel.getFont().getSize() < 16) {
            valueLabel.setFont(FONT_KPI);
        }
        valueLabel.setForeground(valueColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void renderSpecCards(Map<String, String> specs) {
        specsGrid.removeAll();
        for (Map.Entry<String, String> entry : specs.entrySet()) {
            RoundedCard mini = new RoundedCard(new BorderLayout(0, 3), 8, BG_SUBTLE, BORDER);
            mini.setBorder(new EmptyBorder(8, 10, 8, 10));
            JLabel k = new JLabel(entry.getKey());
            k.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            k.setForeground(TEXT_MUTED);

            JLabel v = new JLabel(entry.getValue());
            v.setFont(FONT_BOLD);
            v.setForeground(TEXT_PRIMARY);

            mini.add(k, BorderLayout.NORTH);
            mini.add(v, BorderLayout.CENTER);
            specsGrid.add(mini);
        }
        specsGrid.revalidate();
        specsGrid.repaint();
    }

    private void showRowDetail(String[] r) {
        selectedHostKey = r[0];
        String hostname = r[1];
        String ip = r[2];
        String mac = r[3];
        String lastSeen = r[5];
        String detail = r[6] == null ? "" : r[6];

        txtTargetIp.setText(ip);
        lblSelectedHost.setText(hostname + " (" + ip + ")");
        lblDetailSub.setText("Cập nhật lần cuối: " + lastSeen);
        rawLogArea.setText(detail.isBlank() ? "(Chưa có gói tin chi tiết)" : detail);

        Map<String, String> parsed = new LinkedHashMap<>();
        parsed.put("Hệ điều hành", extractValue(detail, "OS:", "—"));
        parsed.put("Tài khoản", extractValue(detail, "User:", "—"));
        parsed.put("Bộ xử lý (CPU)", extractValue(detail, "CPU Cores:", "—") + (extractValue(detail, "CPU Cores:", "").isEmpty() ? "" : " nhân"));
        parsed.put("Bộ nhớ (RAM)", extractValue(detail, "RAM:", "—"));
        parsed.put("Ổ đĩa (Disk)", extractValue(detail, "Disk C:", "—"));
        parsed.put("Địa chỉ MAC", mac == null || mac.isBlank() ? extractValue(detail, "MAC Address:", "—") : mac);
        renderSpecCards(parsed);
    }

    private static String extractValue(String text, String prefix, String fallback) {
        if (text == null) return fallback;
        for (String line : text.split("\\R")) {
            String t = line.trim();
            if (t.startsWith(prefix)) {
                String val = t.substring(prefix.length()).trim();
                return val.isEmpty() ? fallback : val;
            }
        }
        return fallback;
    }

    private void applyFilter() {
        String q = txtSearch.getText().trim().toLowerCase();
        filteredRows = new ArrayList<>();
        for (String[] r : cachedRows) {
            if (q.isEmpty()
                    || r[1].toLowerCase().contains(q)
                    || r[2].toLowerCase().contains(q)
                    || (r[3] != null && r[3].toLowerCase().contains(q))) {
                filteredRows.add(r);
            }
        }

        tableModel.setRowCount(0);
        int selectedIdx = -1;
        for (int i = 0; i < filteredRows.size(); i++) {
            String[] r = filteredRows.get(i);
            tableModel.addRow(new Object[]{r[1], r[2], r[3], r[4], r[5]});
            if (r[0].equals(selectedHostKey)) {
                selectedIdx = i;
            }
        }

        if (selectedIdx >= 0) {
            hostTable.setRowSelectionInterval(selectedIdx, selectedIdx);
        } else if (!filteredRows.isEmpty() && selectedHostKey == null) {
            hostTable.setRowSelectionInterval(0, 0);
            showRowDetail(filteredRows.get(0));
        }
    }

    private void reloadFromDbAsync() {
        SwingWorker<List<String[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String[]> doInBackground() throws Exception {
                return db.listHosts();
            }

            @Override
            protected void done() {
                try {
                    cachedRows = get();
                    lblTotalHosts.setText(String.valueOf(cachedRows.size()));
                    long onlineCount = cachedRows.stream().filter(r -> "ONLINE".equalsIgnoreCase(r[4])).count();
                    lblOnlineHosts.setText(String.valueOf(onlineCount));
                    applyFilter();
                } catch (Exception ex) {
                    lblStatusFooter.setText("Lỗi đọc H2: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void pullFromIpAsync(String ip) {
        String target = (ip == null || ip.isBlank()) ? "127.0.0.1" : ip;
        lblStatusFooter.setText("Đang kết nối TCP " + target + ":5002...");
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return lanService.pullHostInfo(target);
            }

            @Override
            protected void done() {
                try {
                    String res = get();
                    lblStatusFooter.setText("Đã nhận dữ liệu thành công từ " + target + ":5002");
                    rawLogArea.setText(res);
                    reloadFromDbAsync();
                } catch (Exception ex) {
                    lblStatusFooter.setText("Lỗi kéo TCP từ " + target + ": " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }
}