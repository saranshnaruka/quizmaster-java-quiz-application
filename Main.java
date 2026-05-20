import javax.swing.SwingUtilities;

/**
 * Main.java
 * 
 * ENTRY POINT — Launches the QuizMaster application.
 * 
 * OOP Concepts:
 *   - SwingUtilities.invokeLater() ensures the GUI is created on the
 *     Event Dispatch Thread (EDT), which is required for thread safety
 *     in Java Swing applications.
 * 
 * How to Run:
 *   Step 1 — Setup database (run once):
 *     javac -cp ".;sqlite-jdbc-3.51.3.0.jar" SetupDB.java
 *     java  -cp ".;sqlite-jdbc-3.51.3.0.jar" SetupDB
 * 
 *   Step 2 — Compile all source files:
 *     javac -cp ".;sqlite-jdbc-3.51.3.0.jar" *.java
 * 
 *   Step 3 — Run the application:
 *     java  -cp ".;sqlite-jdbc-3.51.3.0.jar" Main
 * 
 *   (On Mac/Linux replace ";" with ":")
 * 
 * Application Flow:
 *   Main → LoginGUI → MenuGUI → QuizGUI → ResultGUI → HistoryGUI
 *                  ↘ RegisterGUI ↗
 */
public class Main {
    public static void main(String[] args) {
        // Launch GUI on the Event Dispatch Thread (Swing thread safety)
        SwingUtilities.invokeLater(() -> new LoginGUI());
    }
}
