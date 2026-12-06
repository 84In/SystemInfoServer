package vn.com.stapimex.server.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public final class ShadcnSwingTheme {
    public static final Color BG_APP = Color.decode("#F8FAFC");
    public static final Color BG_CARD = Color.decode("#FFFFFF");
    public static final Color BG_SUBTLE = Color.decode("#F4F4F5");
    public static final Color BORDER = Color.decode("#E4E4E7");
    public static final Color TEXT_PRIMARY = Color.decode("#09090B");
    public static final Color TEXT_MUTED = Color.decode("#71717A");

    public static final Color PRIMARY_BG = Color.decode("#18181B");
    public static final Color PRIMARY_HOVER = Color.decode("#27272A");
    public static final Color PRIMARY_FG = Color.decode("#FAFAFA");

    public static final Color EMERALD_BG = Color.decode("#ECFDF5");
    public static final Color EMERALD_FG = Color.decode("#047857");
    public static final Color EMERALD_BORDER = Color.decode("#A7F3D0");

    public static final Color SLATE_BG = Color.decode("#F1F5F9");
    public static final Color SLATE_FG = Color.decode("#475569");

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_UI = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private ShadcnSwingTheme() {
    }

    public static class RoundedCard extends JPanel {
        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        public RoundedCard(LayoutManager layout, int radius, Color fillColor, Color borderColor) {
            super(layout);
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public RoundedCard(LayoutManager layout) {
            this(layout, 12, BG_CARD, BORDER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius);
            g2.setColor(fillColor);
            g2.fill(round);
            g2.setColor(borderColor);
            g2.draw(round);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class ShadcnButton extends JButton {
        private final boolean primary;
        private boolean hovered = false;

        public ShadcnButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setForeground(primary ? PRIMARY_FG : TEXT_PRIMARY);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 8, 8);
            if (primary) {
                g2.setColor(hovered ? PRIMARY_HOVER : PRIMARY_BG);
                g2.fill(round);
            } else {
                g2.setColor(hovered ? BG_SUBTLE : BG_CARD);
                g2.fill(round);
                g2.setColor(BORDER);
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedTextField extends JTextField {
        private final String placeholder;

        public RoundedTextField(String text, String placeholder, int columns) {
            super(text, columns);
            this.placeholder = placeholder;
            setFont(FONT_UI);
            setForeground(TEXT_PRIMARY);
            setBackground(BG_CARD);
            setOpaque(false);
            setBorder(new EmptyBorder(7, 12, 7, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 8, 8);
            g2.setColor(BG_CARD);
            g2.fill(round);
            g2.setColor(isFocusOwner() ? PRIMARY_BG : BORDER);
            g2.draw(round);
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null && !isFocusOwner()) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gText.setColor(TEXT_MUTED);
                gText.setFont(getFont());
                Insets ins = getInsets();
                FontMetrics fm = gText.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gText.drawString(placeholder, ins.left, y);
                gText.dispose();
            }
        }
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_UI);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(Color.decode("#F4F4F5"));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL);
        header.setBackground(BG_SUBTLE);
        header.setForeground(TEXT_MUTED);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setFont(FONT_BOLD);
                lbl.setForeground(TEXT_MUTED);
                lbl.setBackground(BG_SUBTLE);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setBackground(sel ? Color.decode("#F1F5F9") : BG_CARD);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(c == 0 ? FONT_BOLD : (c == 1 || c == 2 ? FONT_MONO : FONT_UI));
                return lbl;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Badge renderer cho cột Trạng thái (cột index 3)
        table.getColumnModel().getColumn(3).setCellRenderer((t, v, sel, foc, r, c) -> {
            String status = v == null ? "OFFLINE" : v.toString().toUpperCase();
            boolean online = "ONLINE".equals(status);
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            wrapper.setBackground(sel ? Color.decode("#F1F5F9") : BG_CARD);

            JLabel pill = new JLabel(status) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Shape r2 = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 999, 999);
                    g2.setColor(online ? EMERALD_BG : SLATE_BG);
                    g2.fill(r2);
                    g2.setColor(online ? EMERALD_BORDER : BORDER);
                    g2.draw(r2);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setForeground(online ? EMERALD_FG : SLATE_FG);
            pill.setBorder(new EmptyBorder(2, 10, 2, 10));
            wrapper.add(pill);
            return wrapper;
        });
    }
}