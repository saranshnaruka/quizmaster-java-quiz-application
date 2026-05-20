import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * UITheme.java
 * 
 * DESIGN SYSTEM — Central class for all colors, fonts, and reusable UI components.
 * 
 * OOP Concepts Used:
 *   - Static Factory Methods: Methods like primaryButton(), textField() create
 *     and return fully-styled components — the caller doesn't need to know
 *     how they are built (Abstraction).
 *   - Constants: All colors and fonts are public static final — shared across
 *     all GUI classes without creating objects.
 *   - Single Responsibility: Only responsible for visual styling.
 * 
 * Color Palette:
 *   - Blue  #106EBE — primary actions, selections, progress
 *   - Mint  #0FFCBE — accents, success, timer, logo
 *   - Navy  #0A0F1E — backgrounds
 */
public class UITheme {

    // ── Color Palette ─────────────────────────────────────────────────────────
    public static final Color BG_DEEP       = new Color(10,  15,  30);   // darkest background
    public static final Color BG_CARD       = new Color(13,  21,  38);   // card/panel background
    public static final Color BG_ELEVATED   = new Color(17,  24,  39);   // input fields, rows
    public static final Color BG_HOVER      = new Color(22,  33,  54);   // hover state

    public static final Color BLUE          = new Color(16, 110, 190);   // #106EBE — primary
    public static final Color BLUE_DARK     = new Color(12,  85, 150);   // pressed state
    public static final Color BLUE_DIM      = new Color(16, 110, 190, 40); // semi-transparent blue

    public static final Color MINT          = new Color(15, 252, 190);   // #0FFCBE — accent
    public static final Color MINT_DIM      = new Color(15, 252, 190, 30); // semi-transparent mint

    public static final Color SUCCESS       = new Color(15, 252, 190);   // correct answers
    public static final Color DANGER        = new Color(248, 113, 113);  // wrong answers / errors
    public static final Color WARNING       = new Color(251, 191,  36);  // timer warning

    public static final Color MUTED         = new Color(100, 116, 139);  // secondary text
    public static final Color TEXT_PRIMARY   = new Color(226, 232, 240); // main text
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // subtitle text
    public static final Color TEXT_HINT      = new Color(71,   85, 105); // placeholder text

    public static final Color BORDER        = new Color(30,  42,  69);   // card borders
    public static final Color BORDER_BRIGHT = new Color(30,  58, 100);   // input borders

    // ── Font System ───────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  24);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_SUB     = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  10);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.BOLD,  20);

    // =========================================================================
    // FACTORY METHODS — Create styled components ready to use
    // =========================================================================

    /** Creates a simple label with custom font and color */
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setOpaque(false);
        return l;
    }

    /** Creates an uppercase field label (e.g., "USERNAME") */
    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(MUTED);
        l.setOpaque(false);
        return l;
    }

    /**
     * Creates a filled Blue primary button.
     * Used for main actions: Sign In, Start Quiz, Submit.
     */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Change shade based on mouse state
                Color c = getModel().isPressed()  ? BLUE_DARK
                        : getModel().isRollover() ? new Color(30, 130, 210)
                        : BLUE;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        applyButtonStyle(btn, Color.WHITE, FONT_SUB);
        return btn;
    }

    /**
     * Creates a ghost (outlined) button.
     * Used for secondary actions: Back, Close, Prev.
     */
    public static JButton ghostButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? BG_HOVER : BG_ELEVATED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_BRIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        applyButtonStyle(btn, TEXT_SECONDARY, FONT_BODY);
        return btn;
    }

    /**
     * Creates a Mint accent button.
     * Used for special actions: History, Submit Quiz.
     */
    public static JButton mintButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MINT_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(15, 252, 190, 90));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        applyButtonStyle(btn, MINT, FONT_SUB);
        return btn;
    }

    /** Applies shared style to all button types */
    private static void applyButtonStyle(JButton btn, Color fg, Font font) {
        btn.setFont(font);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 18, 8, 18));
    }

    /**
     * Creates a styled text input field with placeholder text.
     * Used for username fields.
     */
    public static JTextField textField(String placeholder) {
        JTextField tf = new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_ELEVATED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
                // Draw placeholder when field is empty and not focused
                if (getText().isEmpty() && !isFocusOwner()) {
                    drawPlaceholder(g, placeholder, this);
                }
            }
        };
        applyFieldStyle(tf);
        return tf;
    }

    /**
     * Creates a styled password field with placeholder text.
     * Characters are hidden (shown as dots).
     */
    public static JPasswordField passwordField(String placeholder) {
        JPasswordField pf = new JPasswordField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_ELEVATED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    drawPlaceholder(g, placeholder, this);
                }
            }
        };
        applyFieldStyle(pf);
        return pf;
    }

    /** Shared styling for text and password fields */
    private static void applyFieldStyle(JTextField tf) {
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(BG_ELEVATED);
        tf.setCaretColor(MINT);
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_BRIGHT, 1, true),
            BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
    }

    /** Draws placeholder text inside a field */
    private static void drawPlaceholder(Graphics g, String text, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(TEXT_HINT);
        g2.setFont(FONT_BODY);
        FontMetrics fm = g2.getFontMetrics();
        Insets ins = c.getInsets();
        g2.drawString(text, ins.left,
                      (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    /**
     * Creates a rounded card panel with dark background and border.
     * Used as container for login form, quiz question, result summary etc.
     */
    public static JPanel cardPanel() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    /**
     * Creates the top navigation bar used across all screens.
     * Has a bottom border line to separate it from content.
     */
    public static JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(BORDER);
                g.fillRect(0, getHeight() - 1, getWidth(), 1); // bottom border
            }
        };
        bar.setBackground(BG_CARD);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        return bar;
    }

    /** Creates the "QUIZMASTER" logo label in mint color */
    public static JLabel logoLabel() {
        JLabel l = new JLabel("QUIZMASTER");
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(MINT);
        return l;
    }

    /** Creates the full-window deep navy background panel */
    public static JPanel bgPanel() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(BG_DEEP);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        p.setBackground(BG_DEEP);
        return p;
    }

    /**
     * Creates a small horizontal mint accent line.
     * Used below headings to add a visual accent touch.
     */
    public static JPanel accentLine() {
        JPanel line = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(MINT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 2, 2);
                g2.dispose();
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(28, 2));
        line.setMaximumSize(new Dimension(28, 2));
        line.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        return line;
    }

    /** Sets global Swing Look and Feel to cross-platform (consistent across OS) */
    public static void setGlobalLook() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("OptionPane.background",        BG_CARD);
        UIManager.put("Panel.background",             BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background",            BG_ELEVATED);
        UIManager.put("Button.foreground",            TEXT_PRIMARY);
        UIManager.put("ScrollBar.width",              6);
    }
}
