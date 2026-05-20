import javax.swing.*;
import java.awt.*;

/**
 * RegisterGUI.java
 * 
 * PRESENTATION LAYER — New user registration screen.
 * 
 * OOP Concepts Used:
 *   - Inheritance: Extends JFrame.
 *   - Encapsulation: Input fields stored as private instance variables.
 *   - Event-Driven Programming: Button click triggers handleRegister().
 *   - Delegation: Calls DatabaseManager.registerUser() — does not write
 *     SQL itself.
 * 
 * Validation performed:
 *   - All fields must be filled
 *   - Username must be at least 3 characters
 *   - Password must be at least 4 characters
 *   - Both password fields must match
 * 
 * Flow: RegisterGUI → (on success) → LoginGUI
 */
public class RegisterGUI extends JFrame {

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JLabel         statusLabel;

    public RegisterGUI() {
        setTitle("QuizMaster — Create Account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(420, 520));
        setSize(480, 580);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel bg = UITheme.bgPanel();
        bg.setLayout(new GridBagLayout());
        setContentPane(bg);

        JPanel card = UITheme.cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 40, 36, 40));
        card.setPreferredSize(new Dimension(360, 490));
        card.setMaximumSize(new Dimension(400, 530));

        // Logo
        JLabel logo = UITheme.logoLabel();
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel sp = new JPanel();
        sp.setOpaque(false);
        sp.setMaximumSize(new Dimension(9999, 20));

        JLabel title = UITheme.label("Create Account", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel accentLine = UITheme.accentLine();

        // Info strip
        JPanel strip = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(UITheme.MINT_DIM);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.MINT);
                g.fillRect(0, 0, 2, getHeight()); // left accent line
            }
        };
        strip.setOpaque(false);
        strip.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        strip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        strip.setAlignmentX(Component.LEFT_ALIGNMENT);
        strip.add(UITheme.label("Sign up to track your quiz progress", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));

        // Fields
        usernameField = UITheme.textField("Choose a username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = UITheme.passwordField("Create a password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        confirmField = UITheme.passwordField("Confirm your password");
        confirmField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        confirmField.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusLabel = UITheme.label("", UITheme.FONT_SMALL, UITheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton createBtn = UITheme.primaryButton("Create Account");
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton backBtn = UITheme.ghostButton("Back to Login");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Assemble
        card.add(logo); card.add(sp); card.add(title);
        card.add(Box.createVerticalStrut(8));   card.add(accentLine);
        card.add(Box.createVerticalStrut(14));  card.add(strip);
        card.add(Box.createVerticalStrut(16));
        card.add(fl("USERNAME"));               card.add(Box.createVerticalStrut(5));
        card.add(usernameField);                card.add(Box.createVerticalStrut(12));
        card.add(fl("PASSWORD"));               card.add(Box.createVerticalStrut(5));
        card.add(passwordField);                card.add(Box.createVerticalStrut(12));
        card.add(fl("CONFIRM PASSWORD"));       card.add(Box.createVerticalStrut(5));
        card.add(confirmField);                 card.add(Box.createVerticalStrut(6));
        card.add(statusLabel);                  card.add(Box.createVerticalStrut(16));
        card.add(createBtn);                    card.add(Box.createVerticalStrut(8));
        card.add(backBtn);

        bg.add(card);

        createBtn.addActionListener(e -> handleRegister());
        backBtn.addActionListener(e -> { dispose(); new LoginGUI(); });
        getRootPane().setDefaultButton(createBtn);
    }

    /** Helper to create an aligned field label */
    private JLabel fl(String text) {
        JLabel l = UITheme.fieldLabel(text);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    /**
     * Validates input and calls DatabaseManager to create the account.
     * Uses a Timer to auto-redirect to LoginGUI after success.
     */
    private void handleRegister() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        String c = new String(confirmField.getPassword());

        // Input validation
        if (u.isEmpty() || p.isEmpty() || c.isEmpty()) { err("Please fill in all fields"); return; }
        if (u.length() < 3) { err("Username must be at least 3 characters"); return; }
        if (p.length() < 4) { err("Password must be at least 4 characters"); return; }
        if (!p.equals(c))   { err("Passwords do not match"); confirmField.setText(""); return; }

        boolean success = DatabaseManager.registerUser(u, p);
        if (success) {
            statusLabel.setForeground(UITheme.SUCCESS);
            statusLabel.setText("Account created! Redirecting...");
            // Auto-redirect to login after 1.2 seconds
            Timer t = new Timer(1200, ev -> { dispose(); new LoginGUI(); });
            t.setRepeats(false);
            t.start();
        } else {
            err("Username already taken. Please choose another.");
        }
    }

    private void err(String msg) {
        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setText(msg);
    }
}
