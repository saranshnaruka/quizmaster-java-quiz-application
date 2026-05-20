import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * ResultGUI.java
 * 
 * PRESENTATION LAYER — Displays quiz results and answer review.
 * 
 * OOP Concepts Used:
 *   - Inheritance: Extends JFrame.
 *   - Composition: Receives QuizManager to access questions and user answers.
 *   - Encapsulation: Score and user data are passed via constructor (immutable).
 *   - Polymorphism: paintComponent() is overridden in anonymous inner classes
 *     to draw custom card backgrounds.
 * 
 * Sections displayed:
 *   1. Score hero card — grade badge, score number, percentage
 *   2. Stat chips — correct / wrong / skipped counts
 *   3. Answer review — each question with correct/wrong indicator
 * 
 * Flow: ResultGUI → MenuGUI (Main Menu / Play Again)
 *       ResultGUI → HistoryGUI (modal)
 */
public class ResultGUI extends JFrame {

    private final String      username;
    private final int         userId;
    private final String      subject;
    private final int         score;
    private final int         total;
    private final QuizManager quizManager;

    public ResultGUI(String username, int userId, String subject,
                     int score, int total, QuizManager quizManager) {
        this.username    = username;
        this.userId      = userId;
        this.subject     = subject;
        this.score       = score;
        this.total       = total;
        this.quizManager = quizManager;

        setTitle("QuizMaster — Results");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 520));
        setSize(800, 640);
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
        topBar.add(UITheme.logoLabel(), BorderLayout.WEST);
        topBar.add(UITheme.label(subject + " Quiz", UITheme.FONT_SMALL,
                                 UITheme.TEXT_SECONDARY), BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Scrollable Content ─────────────────────────────────────────────
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 28, 12, 28));

        // Score hero card
        content.add(buildHeroCard());
        content.add(Box.createVerticalStrut(16));

        // Answer review section
        JLabel reviewTitle = UITheme.fieldLabel("ANSWER REVIEW");
        reviewTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(reviewTitle);
        content.add(Box.createVerticalStrut(8));

        List<Question> questions   = quizManager.getQuestions();
        int[]          userAnswers = quizManager.getUserAnswers();

        for (int i = 0; i < questions.size(); i++) {
            JPanel row = buildAnswerRow(i + 1, questions.get(i), userAnswers[i]);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(row);
            content.add(Box.createVerticalStrut(6));
        }

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        root.add(scroll, BorderLayout.CENTER);

        // ── Footer Buttons ─────────────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        footer.setOpaque(false);

        JButton menuBtn  = UITheme.ghostButton("Main Menu");
        JButton retryBtn = UITheme.primaryButton("Play Again");
        JButton histBtn  = UITheme.mintButton("History");

        footer.add(menuBtn);
        footer.add(retryBtn);
        footer.add(histBtn);
        root.add(footer, BorderLayout.SOUTH);

        menuBtn.addActionListener(e  -> { dispose(); new MenuGUI(username, userId); });
        retryBtn.addActionListener(e -> { dispose(); new MenuGUI(username, userId); });
        histBtn.addActionListener(e  -> new HistoryGUI(userId, username, this));
    }

    /**
     * Builds the score hero card at the top of the results screen.
     * Shows: grade badge, score fraction, percentage, stat chips.
     */
    private JPanel buildHeroCard() {
        double pct        = (double) score / total * 100;
        Color  gradeColor = pct >= 80 ? UITheme.MINT
                          : pct >= 50 ? UITheme.WARNING
                          : UITheme.DANGER;
        String badge      = pct >= 90 ? "Excellent!"
                          : pct >= 75 ? "Great Job!"
                          : pct >= 50 ? "Good Effort"
                          : "Keep Practicing";

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                // Subtle blue tint at top
                g2.setColor(UITheme.BLUE_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2 + 10, 10, 10);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(20, 0));
        card.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        // Left: badge + score + percentage
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel badgeLbl = UITheme.label(badge, UITheme.FONT_SUB, gradeColor);
        JLabel scoreLbl = UITheme.label(score + " / " + total,
                              new Font("Segoe UI", Font.BOLD, 36), UITheme.TEXT_PRIMARY);
        JLabel pctLbl   = UITheme.label(String.format("%.0f%% correct", pct),
                              UITheme.FONT_BODY, gradeColor);

        left.add(badgeLbl);
        left.add(Box.createVerticalStrut(4));
        left.add(scoreLbl);
        left.add(pctLbl);

        // Right: 3 stat chips (correct / wrong / skipped)
        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(260, 80));
        stats.add(statChip(String.valueOf(score),              "Correct", UITheme.MINT));
        stats.add(statChip(String.valueOf(total - score),      "Wrong",   UITheme.DANGER));
        stats.add(statChip(String.valueOf(countSkipped()),     "Skipped", UITheme.MUTED));

        card.add(left,  BorderLayout.WEST);
        card.add(stats, BorderLayout.EAST);
        return card;
    }

    /**
     * Builds a single answer review row.
     * Shows a colored left-border indicator (mint=correct, red=wrong, gray=skipped).
     */
    private JPanel buildAnswerRow(int num, Question q, int userAns) {
        boolean correct = (userAns == q.getCorrectOption());
        boolean skipped = (userAns == -1);
        Color   c       = skipped ? UITheme.MUTED
                        : correct  ? UITheme.MINT
                        : UITheme.DANGER;

        JPanel row = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(c); // colored left border
                g2.fillRoundRect(0, 0, 3, getHeight(), 2, 2);
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        // Status dot
        JLabel dot = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 30));
                g2.fillOval(0, 0, 20, 20);
                g2.setColor(c);
                g2.fillOval(6, 6, 8, 8);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(22, 22));

        // Question + answer text
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel qLbl = UITheme.label(
            "<html><body style='width:500px'><b>Q" + num + ".</b> "
                + q.getQuestionText() + "</body></html>",
            UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);

        String detail;
        if (skipped) {
            detail = "Skipped  —  Correct: " + optionText(q, q.getCorrectOption());
        } else if (correct) {
            detail = "Correct: " + optionText(q, userAns);
        } else {
            detail = "Your answer: " + optionText(q, userAns)
                   + "   |   Correct: " + optionText(q, q.getCorrectOption());
        }
        JLabel dLbl = UITheme.label(detail, UITheme.FONT_SMALL, c);

        textPanel.add(qLbl);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(dLbl);

        row.add(dot,       BorderLayout.WEST);
        row.add(textPanel, BorderLayout.CENTER);
        return row;
    }

    /** Creates a small statistic chip (value + label) */
    private JPanel statChip(String value, String label, Color color) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel vl = UITheme.label(value, new Font("Segoe UI", Font.BOLD, 22), color);
        vl.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel ll = UITheme.label(label, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        ll.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(vl);
        p.add(Box.createVerticalStrut(2));
        p.add(ll);
        return p;
    }

    /** Returns option text (e.g., "B. Binary Search") for a given option number */
    private String optionText(Question q, int n) {
        switch (n) {
            case 1: return "A. " + q.getOption1();
            case 2: return "B. " + q.getOption2();
            case 3: return "C. " + q.getOption3();
            case 4: return "D. " + q.getOption4();
            default: return "—";
        }
    }

    /** Counts how many questions the user did not answer */
    private int countSkipped() {
        int count = 0;
        for (int a : quizManager.getUserAnswers()) {
            if (a == -1) count++;
        }
        return count;
    }
}
