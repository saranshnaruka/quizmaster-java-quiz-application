import javax.swing.*;
import java.awt.*;

/**
 * LoginGUI.java
 * 
 * PRESENTATION LAYER — Login screen of the QuizMaster application.
 * 
 * OOP Concepts Used:
 *   - Inheritance: Extends JFrame (is-a JFrame).
 *   - Encapsulation: Input fields are private instance variables.
 *   - Event-Driven Programming: ActionListeners respond to button clicks.
 *   - Separation of Concerns: Login logic delegates to DatabaseManager —
 *     this class only handles UI and user input.
 * 
 * Flow: LoginGUI → (on success) → MenuGUI
 *       LoginGUI → (create account) → RegisterGUI
 */
public class LoginGUI extends JFrame {

    // Private fields — only this class can access these directly
    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JLabel        statusLabel;   // shows error messages

    /** Constructor — builds the login window */
    public LoginGUI() {
        UITheme.setGlobalLook();
        setTitle("QuizMaster — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(420, 500));
        setSize(480, 560);
        setLocationRelativeTo(null); // center on screen
        buildUI();
        setVisible(true);
    }

    /** Builds and assembles all UI components */
    private void buildUI() {
        JPanel bg = UITheme.bgPanel();
        bg.setLayout(new GridBagLayout()); // centers the card
        setContentPane(bg);

        // ── Card Container ─────────────────────────────────────────────────
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 40, 36, 40));
        card.setPreferredSize(new Dimension(360, 440));
        card.setMaximumSize(new Dimension(400, 480));

        // ── Logo ───────────────────────────────────────────────────────────
        JLabel logo = UITheme.logoLabel();
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Title ──────────────────────────────────────────────────────────
        JPanel sp = new JPanel();
        sp.setOpaque(false);
        sp.setMaximumSize(new Dimension(9999, 20));

        JLabel title = UITheme.label("Welcome back", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel accentLine = UITheme.accentLine(); // mint underline

        // ── Username Field ─────────────────────────────────────────────────
        JLabel userLbl = UITheme.fieldLabel("USERNAME");
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = UITheme.textField("Enter your username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Password Field ─────────────────────────────────────────────────
        JLabel passLbl = UITheme.fieldLabel("PASSWORD");
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = UITheme.passwordField("Enter your password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Status Label (shows error messages) ───────────────────────────
        statusLabel = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Buttons ────────────────────────────────────────────────────────
        JButton loginBtn = UITheme.primaryButton("Sign In");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton regBtn = UITheme.ghostButton("Create Account");
        regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // ── Assemble Card ──────────────────────────────────────────────────
        card.add(logo);
        card.add(sp);
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(accentLine);
        card.add(Box.createVerticalStrut(20));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(6));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(regBtn);

        bg.add(card);

        // ── Event Listeners ────────────────────────────────────────────────
        loginBtn.addActionListener(e -> handleLogin());
        regBtn.addActionListener(e -> { dispose(); new RegisterGUI(); });
        passwordField.addActionListener(e -> handleLogin()); // Enter key submits
        getRootPane().setDefaultButton(loginBtn);
    }

    /**
     * Handles login button click.
     * Validates input, then calls DatabaseManager to verify credentials.
     * On success: opens MenuGUI. On failure: shows error message.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Basic input validation
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please fill in all fields");
            return;
        }

        // Delegate authentication to DatabaseManager
        boolean success = DatabaseManager.loginUser(username, password);

        if (success) {
            int userId = DatabaseManager.getUserId(username);
            dispose();                          // close login window
            new MenuGUI(username, userId);      // open main menu
        } else {
            statusLabel.setText("Invalid username or password");
            passwordField.setText(""); // clear password for security
        }
    }
}
