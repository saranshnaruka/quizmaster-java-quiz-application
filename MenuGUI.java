import javax.swing.*;
import java.awt.*;

/**
 * MenuGUI.java
 * 
 * PRESENTATION LAYER — Main dashboard screen after login.
 * 
 * OOP Concepts Used:
 *   - Inheritance: Extends JFrame.
 *   - Encapsulation: Selected subject and duration stored as private fields.
 *   - Event-Driven Programming: Toggle buttons update state on click.
 *   - Anonymous Inner Classes / Lambda: Used for button ActionListeners.
 * 
 * The user selects:
 *   1. A subject (DSA, OOP, DBMS, CN, OS, Math)
 *   2. A time duration (5, 10, 15, 20, or 30 minutes)
 * 
 * Then clicks "Start Quiz" which opens QuizGUI.
 * 
 * Flow: MenuGUI → QuizGUI
 *       MenuGUI → HistoryGUI (modal dialog)
 */
public class MenuGUI extends JFrame {

    private final String username;
    private final int    userId;

    private String selectedSubject = null;  // set when user clicks a subject
    private int    selectedMinutes = 10;    // default duration

    private JLabel statusLabel;

    // Available choices
    private static final String[] SUBJECTS  = {"DSA", "OOP", "DBMS", "CN", "OS", "Math"};
    private static final int[]    DURATIONS = {5, 10, 15, 20, 30};

    public MenuGUI(String username, int userId) {
        this.username = username;
        this.userId   = userId;
        setTitle("QuizMaster — Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(600, 500));
        setSize(720, 580);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = UITheme.bgPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Top Bar ────────────────────────────────────────────────────────
        JPanel topBar = UITheme.topBar();
        JLabel logo = UITheme.logoLabel();

        JButton histBtn = UITheme.mintButton("History");
        histBtn.setMargin(new Insets(4, 12, 4, 12));
        histBtn.addActionListener(e -> new HistoryGUI(userId, username, this));

        topBar.add(logo, BorderLayout.WEST);
        topBar.add(histBtn, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Main Content Area ──────────────────────────────────────────────
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(28, 32, 20, 32));

        // Greeting
        JLabel greeting = UITheme.label("Hello, " + username, UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subGreeting = UITheme.label("Pick a subject and duration to start your quiz",
                                           UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
        subGreeting.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Subject Selection Grid ─────────────────────────────────────────
        JLabel subjTitle = UITheme.fieldLabel("CHOOSE SUBJECT");
        subjTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel subjectGrid = new JPanel(new GridLayout(2, 3, 10, 10));
        subjectGrid.setOpaque(false);
        subjectGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        subjectGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup subjectGroup = new ButtonGroup();
        for (String subj : SUBJECTS) {
            JToggleButton tb = makeSubjectToggle(subj);
            subjectGroup.add(tb);
            subjectGrid.add(tb);
        }

        // ── Duration Selection Row ─────────────────────────────────────────
        JLabel durTitle = UITheme.fieldLabel("SET DURATION");
        durTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel timeRow = new JPanel(new GridLayout(1, 5, 10, 0));
        timeRow.setOpaque(false);
        timeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup timeGroup = new ButtonGroup();
        for (int mins : DURATIONS) {
            JToggleButton tb = makeTimeToggle(mins);
            timeGroup.add(tb);
            timeRow.add(tb);
            if (mins == selectedMinutes) tb.setSelected(true); // default selection
        }

        // Status label for validation error
        statusLabel = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Start button
        JButton startBtn = UITheme.primaryButton("Start Quiz");
        startBtn.setFont(UITheme.FONT_HEADING);
        startBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        startBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        startBtn.addActionListener(e -> handleStart());

        // ── Assemble ───────────────────────────────────────────────────────
        center.add(greeting);
        center.add(Box.createVerticalStrut(4));
        center.add(subGreeting);
        center.add(Box.createVerticalStrut(28));
        center.add(subjTitle);
        center.add(Box.createVerticalStrut(10));
        center.add(subjectGrid);
        center.add(Box.createVerticalStrut(24));
        center.add(durTitle);
        center.add(Box.createVerticalStrut(10));
        center.add(timeRow);
        center.add(Box.createVerticalStrut(8));
        center.add(statusLabel);
        center.add(Box.createVerticalStrut(20));
        center.add(startBtn);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);
    }

    /**
     * Creates a subject toggle button with blue highlight when selected.
     * ButtonGroup ensures only one subject is selected at a time.
     */
    private JToggleButton makeSubjectToggle(String label) {
        JToggleButton tb = new JToggleButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(UITheme.BLUE_DIM);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(UITheme.BLUE);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                } else {
                    g2.setColor(getModel().isRollover() ? UITheme.BG_HOVER : UITheme.BG_ELEVATED);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(UITheme.BORDER_BRIGHT);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tb.setFont(UITheme.FONT_SUB);
        tb.setForeground(UITheme.TEXT_PRIMARY);
        tb.setContentAreaFilled(false);
        tb.setBorderPainted(false);
        tb.setFocusPainted(false);
        tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tb.addActionListener(e -> {
            selectedSubject = label;
            statusLabel.setText(""); // clear validation error
        });
        return tb;
    }

    /**
     * Creates a duration toggle button with mint highlight when selected.
     */
    private JToggleButton makeTimeToggle(int mins) {
        JToggleButton tb = new JToggleButton(mins + " min") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(UITheme.MINT_DIM);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(new Color(15, 252, 190, 100));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                } else {
                    g2.setColor(getModel().isRollover() ? UITheme.BG_HOVER : UITheme.BG_ELEVATED);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(UITheme.BORDER_BRIGHT);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tb.setFont(UITheme.FONT_BODY);
        tb.setForeground(UITheme.TEXT_SECONDARY);
        tb.setContentAreaFilled(false);
        tb.setBorderPainted(false);
        tb.setFocusPainted(false);
        tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tb.addActionListener(e -> selectedMinutes = mins);
        return tb;
    }

    /** Validates selection and starts the quiz */
    private void handleStart() {
        if (selectedSubject == null) {
            statusLabel.setText("Please select a subject first");
            return;
        }
        dispose();
        new QuizGUI(username, userId, selectedSubject, selectedMinutes * 60);
    }
}
