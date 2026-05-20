import javax.swing.*;
import java.awt.*;

/**
 * QuizGUI.java
 * 
 * PRESENTATION LAYER — The main quiz-taking screen.
 * 
 * OOP Concepts Used:
 *   - Inheritance: Extends JFrame.
 *   - Composition: Contains QuizManager and TimerManager as fields.
 *   - Encapsulation: All state is private; GUI only calls methods on managers.
 *   - Event-Driven Programming: Buttons, radio buttons, dot navigator all
 *     use ActionListeners / MouseListeners.
 *   - Callback / Runnable: TimerManager callbacks update the UI safely.
 * 
 * Features:
 *   - Displays questions with 4 options (A/B/C/D badge style)
 *   - Live countdown timer (turns red when < 1 min remaining)
 *   - Progress bar showing answered questions
 *   - Dot navigator — click any dot to jump to that question
 *   - Prev / Next navigation
 *   - Auto-submit when timer reaches 0
 * 
 * Flow: QuizGUI → ResultGUI (on submit or time up)
 *       QuizGUI → MenuGUI  (on exit)
 */
public class QuizGUI extends JFrame {

    private final String username;
    private final int    userId;
    private final String subject;

    // Manager objects — QuizGUI delegates logic to these
    private QuizManager  quizManager;
    private TimerManager timerManager;

    // UI Components that need to be updated dynamically
    private JLabel        timerLabel;
    private JLabel        progressLabel;
    private JLabel        questionNumLabel;
    private JLabel        questionTextLabel;
    private JRadioButton[] optionBtns;
    private ButtonGroup   optionGroup;
    private JButton       prevBtn, nextBtn, submitBtn;
    private JLabel[]      dotLabels;
    private JProgressBar  progressBar;

    public QuizGUI(String username, int userId, String subject, int totalSeconds) {
        this.username = username;
        this.userId   = userId;
        this.subject  = subject;

        quizManager = new QuizManager(subject);

        // Guard: if no questions exist for subject, go back to menu
        if (quizManager.getTotalQuestions() == 0) {
            JOptionPane.showMessageDialog(null,
                "No questions found for: " + subject,
                "QuizMaster", JOptionPane.WARNING_MESSAGE);
            new MenuGUI(username, userId);
            return;
        }

        setTitle("QuizMaster — " + subject);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // handle manually
        setMinimumSize(new Dimension(680, 540));
        setSize(860, 620);
        setLocationRelativeTo(null);

        // Confirm before closing window
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmExit();
            }
        });

        buildUI();
        setVisible(true);

        // Start timer AFTER UI is visible
        timerManager = new TimerManager(totalSeconds, this::onTick, this::onTimeUp);
        timerManager.start();

        loadQuestion(); // display first question
    }

    private void buildUI() {
        JPanel root = UITheme.bgPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Top Bar ────────────────────────────────────────────────────────
        JPanel topBar = UITheme.topBar();
        topBar.setLayout(new BorderLayout(12, 0));

        // Left side: logo + subject pill + progress
        JPanel leftInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftInfo.setOpaque(false);

        JLabel logo = UITheme.logoLabel();

        JLabel sep = UITheme.label("|", UITheme.FONT_BODY, UITheme.BORDER_BRIGHT);

        // Subject pill label with blue border
        JLabel subPill = UITheme.label(" " + subject + " ", UITheme.FONT_SUB, UITheme.BLUE);
        subPill.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(16, 110, 190, 60), 1, true),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));

        progressLabel = UITheme.label("Q1 / " + quizManager.getTotalQuestions(),
                                      UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        leftInfo.add(logo); leftInfo.add(sep);
        leftInfo.add(subPill); leftInfo.add(progressLabel);

        // Right side: timer with mint background
        timerLabel = new JLabel("--:--") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.MINT_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.setColor(new Color(15, 252, 190, 70));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        timerLabel.setFont(UITheme.FONT_MONO);
        timerLabel.setForeground(UITheme.MINT);
        timerLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        timerLabel.setOpaque(false);

        topBar.add(leftInfo,   BorderLayout.WEST);
        topBar.add(timerLabel, BorderLayout.EAST);

        // Thin progress bar below the top bar
        progressBar = new JProgressBar(0, quizManager.getTotalQuestions());
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setBackground(UITheme.BG_ELEVATED);
        progressBar.setForeground(UITheme.BLUE);
        progressBar.setBorder(null);
        progressBar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 2));

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setOpaque(false);
        topSection.add(topBar,     BorderLayout.CENTER);
        topSection.add(progressBar, BorderLayout.SOUTH);
        root.add(topSection, BorderLayout.NORTH);

        // ── Question Card ──────────────────────────────────────────────────
        JPanel centerPad = new JPanel(new BorderLayout());
        centerPad.setOpaque(false);
        centerPad.setBorder(BorderFactory.createEmptyBorder(18, 28, 10, 28));

        JPanel qCard = UITheme.cardPanel();
        qCard.setLayout(new BorderLayout(0, 16));
        qCard.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Question number + text at top
        questionNumLabel  = UITheme.label("QUESTION 1", UITheme.FONT_LABEL, UITheme.BLUE);
        questionTextLabel = UITheme.label("", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        questionTextLabel.setVerticalAlignment(SwingConstants.TOP);

        JPanel qTop = new JPanel();
        qTop.setOpaque(false);
        qTop.setLayout(new BoxLayout(qTop, BoxLayout.Y_AXIS));
        qTop.add(questionNumLabel);
        qTop.add(Box.createVerticalStrut(8));
        qTop.add(questionTextLabel);

        // Answer options panel
        JPanel optPanel = new JPanel();
        optPanel.setOpaque(false);
        optPanel.setLayout(new BoxLayout(optPanel, BoxLayout.Y_AXIS));
        optionGroup = new ButtonGroup();
        optionBtns  = new JRadioButton[4];
        String[] letters = {"A", "B", "C", "D"};

        for (int i = 0; i < 4; i++) {
            optionBtns[i] = makeOptionButton(letters[i], i + 1);
            optionGroup.add(optionBtns[i]);
            optPanel.add(optionBtns[i]);
            if (i < 3) optPanel.add(Box.createVerticalStrut(6));
        }

        qCard.add(qTop,    BorderLayout.NORTH);
        qCard.add(optPanel, BorderLayout.CENTER);
        centerPad.add(qCard);
        root.add(centerPad, BorderLayout.CENTER);

        // ── Bottom Bar ─────────────────────────────────────────────────────
        JPanel bottomBar = new JPanel(new BorderLayout(0, 8));
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(0, 28, 18, 28));

        // Dot navigator — one dot per question
        JPanel dotRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        dotRow.setOpaque(false);
        dotLabels = new JLabel[quizManager.getTotalQuestions()];
        for (int i = 0; i < dotLabels.length; i++) {
            dotLabels[i] = makeDot(i);
            dotRow.add(dotLabels[i]);
        }

        prevBtn   = UITheme.ghostButton("Prev");
        nextBtn   = UITheme.primaryButton("Next");
        submitBtn = UITheme.mintButton("Submit Quiz");
        submitBtn.setVisible(false); // only show on last question

        JPanel navBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navBtns.setOpaque(false);
        navBtns.add(prevBtn);
        navBtns.add(nextBtn);
        navBtns.add(submitBtn);

        bottomBar.add(dotRow,   BorderLayout.CENTER);
        bottomBar.add(navBtns, BorderLayout.EAST);
        root.add(bottomBar, BorderLayout.SOUTH);

        // ── Button Events ──────────────────────────────────────────────────
        prevBtn.addActionListener(e -> {
            saveCurrentAnswer();
            quizManager.previous();
            loadQuestion();
        });
        nextBtn.addActionListener(e -> {
            saveCurrentAnswer();
            quizManager.next();
            loadQuestion();
        });
        submitBtn.addActionListener(e -> confirmSubmit());
    }

    /**
     * Creates a custom radio button with letter badge (A/B/C/D).
     * Draws a filled blue circle for the letter when selected,
     * an outlined circle when not selected.
     */
    private JRadioButton makeOptionButton(String letter, int optionNum) {
        JRadioButton rb = new JRadioButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Background
                if (isSelected()) {
                    g2.setColor(UITheme.BLUE_DIM);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(UITheme.BLUE);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                } else {
                    g2.setColor(getModel().isRollover() ? UITheme.BG_HOVER
                                                        : UITheme.BG_ELEVATED);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(UITheme.BORDER);
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                }

                // Letter badge circle
                int bSize = 20, bx = 12, by = (getHeight() - bSize) / 2;
                if (isSelected()) {
                    g2.setColor(UITheme.BLUE);
                    g2.fillRoundRect(bx, by, bSize, bSize, 4, 4);
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(UITheme.BORDER_BRIGHT);
                    g2.drawRoundRect(bx, by, bSize, bSize, 4, 4);
                    g2.setColor(UITheme.MUTED);
                }
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(letter,
                    bx + (bSize - fm.stringWidth(letter)) / 2,
                    by + (bSize + fm.getAscent() - fm.getDescent()) / 2);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        rb.setFont(UITheme.FONT_BODY);
        rb.setForeground(UITheme.TEXT_PRIMARY);
        rb.setOpaque(false);
        rb.setContentAreaFilled(false);
        rb.setBorderPainted(false);
        rb.setFocusPainted(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rb.setBorder(BorderFactory.createEmptyBorder(9, 42, 9, 14));
        rb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        rb.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Record answer when option is selected
        rb.addActionListener(e -> {
            quizManager.recordAnswer(optionNum);
            updateDots();
        });
        return rb;
    }

    /**
     * Creates a small circular dot for the question navigator.
     * Color meaning: Blue = current, Mint = answered, Gray = unanswered.
     * Clicking a dot jumps to that question.
     */
    private JLabel makeDot(int index) {
        JLabel dot = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getForeground());
                // Current dot is slightly larger
                int s   = (index == quizManager.getCurrentIndex()) ? 8 : 6;
                int off = (10 - s) / 2;
                g2.fillOval(off, off, s, s);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setForeground(UITheme.BORDER_BRIGHT);
        dot.setToolTipText("Question " + (index + 1));
        dot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dot.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                saveCurrentAnswer();
                quizManager.goTo(index);
                loadQuestion();
            }
        });
        return dot;
    }

    /**
     * Loads the current question from QuizManager and updates all UI elements:
     * question text, options, saved answer, progress bar, navigation buttons.
     */
    private void loadQuestion() {
        Question q     = quizManager.getCurrentQuestion();
        int      idx   = quizManager.getCurrentIndex();
        int      total = quizManager.getTotalQuestions();

        questionNumLabel.setText("QUESTION " + (idx + 1) + " OF " + total);
        questionTextLabel.setText(
            "<html><body style='width:560px'>" + q.getQuestionText() + "</body></html>");

        // Set option texts
        optionGroup.clearSelection();
        optionBtns[0].setText(q.getOption1());
        optionBtns[1].setText(q.getOption2());
        optionBtns[2].setText(q.getOption3());
        optionBtns[3].setText(q.getOption4());

        // Restore saved answer if user already answered this question
        int saved = quizManager.getUserAnswerForCurrent();
        if (saved != -1) optionBtns[saved - 1].setSelected(true);

        // Update navigation state
        progressLabel.setText("Q" + (idx + 1) + " / " + total);
        progressBar.setValue(quizManager.getAnsweredCount());
        prevBtn.setEnabled(quizManager.hasPrevious());

        boolean isLastQuestion = !quizManager.hasNext();
        nextBtn.setVisible(!isLastQuestion);
        submitBtn.setVisible(isLastQuestion);

        updateDots();
        repaint();
    }

    /** Updates dot colors based on answer state */
    private void updateDots() {
        for (int i = 0; i < dotLabels.length; i++) {
            if (i == quizManager.getCurrentIndex()) {
                dotLabels[i].setForeground(UITheme.BLUE);       // current
            } else if (quizManager.isAnswered(i)) {
                dotLabels[i].setForeground(UITheme.MINT);        // answered
            } else {
                dotLabels[i].setForeground(UITheme.BORDER_BRIGHT); // unanswered
            }
            dotLabels[i].repaint();
        }
        progressBar.setValue(quizManager.getAnsweredCount());
    }

    /** Saves the currently selected radio button as the answer */
    private void saveCurrentAnswer() {
        for (int i = 0; i < 4; i++) {
            if (optionBtns[i].isSelected()) {
                quizManager.recordAnswer(i + 1);
                return;
            }
        }
    }

    /** Called every second by TimerManager — updates timer display */
    private void onTick() {
        timerLabel.setText(timerManager.getFormattedTime());
        int remaining = timerManager.getRemainingSeconds();
        if (remaining <= 60) {
            timerLabel.setForeground(UITheme.DANGER);   // red when < 1 min
        } else if (remaining <= 180) {
            timerLabel.setForeground(UITheme.WARNING);  // yellow when < 3 min
        }
        timerLabel.repaint();
    }

    /** Called by TimerManager when time reaches 0 — auto submits quiz */
    private void onTimeUp() {
        saveCurrentAnswer();
        JOptionPane.showMessageDialog(this,
            "Time's up! Your quiz has been submitted.",
            "Time Up", JOptionPane.INFORMATION_MESSAGE);
        finalizeQuiz();
    }

    /** Confirms before submitting — warns about unanswered questions */
    private void confirmSubmit() {
        saveCurrentAnswer();
        int unanswered = quizManager.getTotalQuestions() - quizManager.getAnsweredCount();
        String msg = unanswered > 0
            ? unanswered + " question(s) are unanswered. Submit anyway?"
            : "Submit your quiz now?";
        int choice = JOptionPane.showConfirmDialog(this, msg, "Submit Quiz",
                         JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) finalizeQuiz();
    }

    /**
     * Calculates score, saves result to database, opens ResultGUI.
     * This is the final step of the quiz.
     */
    private void finalizeQuiz() {
        if (timerManager != null) timerManager.stop();
        int score = quizManager.calculateScore();
        DatabaseManager.saveResult(userId, subject, score,
                                   quizManager.getTotalQuestions());
        dispose();
        new ResultGUI(username, userId, subject, score,
                      quizManager.getTotalQuestions(), quizManager);
    }

    /** Asks user to confirm before exiting mid-quiz */
    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Exit the quiz? Your progress will not be saved.",
            "Quit Quiz", JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (timerManager != null) timerManager.stop();
            dispose();
            new MenuGUI(username, userId);
        }
    }
}
