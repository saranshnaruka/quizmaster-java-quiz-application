import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager.java
 * 
 * DATA ACCESS LAYER — Handles all communication with the SQLite database.
 * 
 * OOP Concepts Used:
 *   - Static Methods: All methods are static so they can be called without
 *     creating an object (DatabaseManager.loginUser(...)).
 *   - Encapsulation: The DB_URL is private and cannot be changed externally.
 *   - Abstraction: GUI classes don't know HOW data is fetched — they just
 *     call a method and get a result.
 * 
 * Database Tables Used:
 *   - users        : stores username and password
 *   - questions    : stores quiz questions per subject
 *   - results      : stores quiz scores per user
 */
public class DatabaseManager {

    // Database file path — stored as a constant (private + final)
    private static final String DB_URL = "jdbc:sqlite:quiz.db";

    /**
     * Opens and returns a connection to the SQLite database.
     * Called internally by all other methods.
     */
    public static Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

    /**
     * Registers a new user by inserting into the users table.
     * Returns true if successful, false if username is already taken.
     * 
     * Uses PreparedStatement to prevent SQL Injection attacks.
     */
    public static boolean registerUser(String username, String password) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            // Username already exists (UNIQUE constraint violated)
            System.out.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Verifies login credentials by querying the users table.
     * Returns true if a matching username+password row is found.
     */
    public static boolean loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next(); // true if at least one row exists

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returns the user_id for a given username.
     * Used after login to track results under the correct user.
     */
    public static int getUserId(String username) {
        String sql = "SELECT user_id FROM users WHERE username=?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("user_id");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // -1 means user not found
    }

    /**
     * Fetches all questions for a given subject from the database.
     * Returns a List of Question objects.
     * 
     * OOP: Returns a typed List<Question> — demonstrates use of
     *      Collections and the Question model class together.
     */
    public static List<Question> getQuestionsBySubject(String subject) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE subject=?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, subject);
            ResultSet rs = pstmt.executeQuery();

            // Each row in ResultSet becomes a Question object
            while (rs.next()) {
                Question q = new Question(
                    rs.getInt("question_id"),
                    rs.getString("subject"),
                    rs.getString("question_text"),
                    rs.getString("option1"),
                    rs.getString("option2"),
                    rs.getString("option3"),
                    rs.getString("option4"),
                    rs.getInt("correct_option")
                );
                questions.add(q);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return questions;
    }

    /**
     * Saves the quiz result to the results table after the quiz ends.
     * datetime('now') automatically records the current timestamp.
     */
    public static void saveResult(int userId, String subject,
                                  int score, int totalQuestions) {
        String sql = "INSERT INTO results(user_id, subject, score, " +
                     "total_questions, date_taken) VALUES(?,?,?,?,datetime('now'))";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, subject);
            pstmt.setInt(3, score);
            pstmt.setInt(4, totalQuestions);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
