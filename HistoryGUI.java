import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

/**
 * HistoryGUI.java
 * 
 * PRESENTATION LAYER — Shows the user's complete quiz history.
 * 
 * OOP Concepts Used:
 *   - Inheritance: Extends JDialog (modal window attached to a parent frame).
 *   - Encapsulation: userId is private; history query is inside loadHistory().
 *   - Database Access: Directly queries the results table using JDBC.
 *   - Custom Rendering: JTable uses a custom TableCellRenderer to color-code
 *     percentage scores (green / yellow / red).
 * 
 * Displayed Information:
 *   - Summary stats: Total attempts, Best score, Average score
 *   - Table: Subject | Score | Total | Result % | Date
 */
public class HistoryGUI extends JDialog {

    private final int    userId;
    private final String username;

    public HistoryGUI(int userId, String username, JFrame parent) {
        super(parent, "Quiz History", false); // false = non-blocking modal
        this.userId   = userId;
        this.username = username;
        setMinimumSize(new Dimension(600, 480));
        setSize(680, 540);
        setLocationRelativeTo(parent);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = UITheme.bgPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Top Bar ────────────────────────────────────────────────────────
        JPanel topBar = UITheme.topBar();

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(UITheme.label("Quiz History", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY));
        titleBlock.add(UITheme.label("@" + username, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));

        JButton closeBtn = UITheme.ghostButton("Close");
        closeBtn.addActionListener(e -> dispose());

        topBar.add(titleBlock, BorderLayout.WEST);
        topBar.add(closeBtn,   BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Content ────────────────────────────────────────────────────────
        List<Object[]> rows = loadHistory(); // fetch data from DB

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        if (rows.isEmpty()) {
            // Empty state
            JLabel empty = UITheme.label(
                "No quiz history yet. Take your first quiz!",
                UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(Box.createVerticalGlue());
            content.add(empty);
            content.add(Box.createVerticalGlue());
        } else {
            // Stats summary
            content.add(buildStatsPanel(rows));
            content.add(Box.createVerticalStrut(14));

            // Results table
            content.add(buildTable(rows));
        }

        root.add(content, BorderLayout.CENTER);
    }

    /**
     * Builds 3 summary stat chips: Total, Best, Average.
     * Uses the loaded rows to calculate statistics.
     */
    private JPanel buildStatsPanel(List<Object[]> rows) {
        double totalPct = 0;
        double best     = 0;
        for (Object[] row : rows) {
            double pct = Double.parseDouble(row[4].toString().replace("%", ""));
            totalPct += pct;
            if (pct > best) best = pct;
        }
        double avg = totalPct / rows.size();

        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(miniStat(String.valueOf(rows.size()),       "Total Attempts", UITheme.BLUE));
        panel.add(miniStat(String.format("%.0f%%", best),    "Best Score",     UITheme.MINT));
        panel.add(miniStat(String.format("%.0f%%", avg),     "Average Score",  UITheme.WARNING));
        return panel;
    }

    /** Creates a single stat box */
    private JPanel miniStat(String val, String lbl, Color color) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel vl = UITheme.label(val, new Font("Segoe UI", Font.BOLD, 20), color);
        vl.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel ll = UITheme.label(lbl, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        ll.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(vl);
        p.add(Box.createVerticalStrut(2));
        p.add(ll);
        return p;
    }

    /**
     * Creates and styles the results JTable.
     * Columns: #, Subject, Score, Total, Result %, Date.
     */
    private JScrollPane buildTable(List<Object[]> rows) {
        String[]   cols = {"#", "Subject", "Score", "Total", "Result", "Date"};
        Object[][] data = rows.toArray(new Object[0][]);

        JTable table = new JTable(data, cols) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // General styling
        table.setBackground(UITheme.BG_CARD);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(34);
        table.setGridColor(UITheme.BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(UITheme.BG_HOVER);
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(UITheme.BG_ELEVATED);
        header.setForeground(UITheme.MUTED);
        header.setFont(UITheme.FONT_LABEL);
        header.setBorder(BorderFactory.createMatteBorder(
                         0, 0, 1, 0, UITheme.BORDER_BRIGHT));
        header.setReorderingAllowed(false);

        // Column widths
        int[] widths = {36, 100, 60, 60, 90, 180};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Center-align numeric columns
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        center.setBackground(UITheme.BG_CARD);
        center.setForeground(UITheme.TEXT_PRIMARY);
        for (int i : new int[]{0, 2, 3}) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        // Color-coded percentage renderer for the "Result" column
        table.getColumnModel().getColumn(4).setCellRenderer(
            (tbl, value, isSelected, hasFocus, row, col) -> {
                JLabel l = new JLabel(value.toString(), SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setOpaque(true);
                double pct = 0;
                try { pct = Double.parseDouble(value.toString().replace("%", "")); }
                catch (Exception ignored) {}
                // Green = pass, Yellow = borderline, Red = fail
                Color c = pct >= 80 ? UITheme.MINT
                        : pct >= 50 ? UITheme.WARNING
                        : UITheme.DANGER;
                l.setForeground(c);
                l.setBackground(isSelected ? UITheme.BG_HOVER : UITheme.BG_CARD);
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return l;
            }
        );

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setBackground(UITheme.BG_DEEP);
        sp.getViewport().setOpaque(true);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sp;
    }

    /**
     * Loads quiz history for this user from the database.
     * Returns a List of Object arrays, each representing one table row.
     */
    private List<Object[]> loadHistory() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT subject, score, total_questions, date_taken " +
                     "FROM results WHERE user_id=? ORDER BY date_taken DESC";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            int idx = 1;
            while (rs.next()) {
                int    s   = rs.getInt("score");
                int    tot = rs.getInt("total_questions");
                double pct = tot > 0 ? (double) s / tot * 100 : 0;
                rows.add(new Object[]{
                    idx++,
                    rs.getString("subject"),
                    s,
                    tot,
                    String.format("%.0f%%", pct),
                    rs.getString("date_taken")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }
}
