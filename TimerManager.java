import javax.swing.Timer;

/**
 * TimerManager.java
 * 
 * UTILITY CLASS — Manages the countdown timer during a quiz.
 * 
 * OOP Concepts Used:
 *   - Encapsulation: Timer state is private; only controlled via start/stop.
 *   - Callback Pattern: Uses Runnable (functional interface) to notify
 *     QuizGUI on each tick and when time runs out — without creating a
 *     dependency on the GUI class directly.
 *   - Composition: Uses javax.swing.Timer internally.
 * 
 * Why javax.swing.Timer?
 *   It fires events on the Swing Event Dispatch Thread (EDT), which is
 *   required for safely updating GUI components like labels.
 */
public class TimerManager {

    // ── Private State ─────────────────────────────────────────────────────────
    private Timer   swingTimer;       // fires every 1000ms (1 second)
    private int     remainingSeconds; // countdown value
    private Runnable onTick;          // called every second (updates timer label)
    private Runnable onTimeUp;        // called when time reaches 0 (auto-submit)

    /**
     * Constructor — sets up the timer but does NOT start it yet.
     * 
     * @param totalSeconds  Total quiz duration in seconds
     * @param onTick        Code to run every second (update the display)
     * @param onTimeUp      Code to run when time runs out (submit quiz)
     */
    public TimerManager(int totalSeconds, Runnable onTick, Runnable onTimeUp) {
        this.remainingSeconds = totalSeconds;
        this.onTick    = onTick;
        this.onTimeUp  = onTimeUp;

        // Create a Swing timer that fires every 1 second (1000 milliseconds)
        swingTimer = new Timer(1000, e -> {
            remainingSeconds--;         // count down
            if (onTick != null) onTick.run();  // update timer label in GUI

            if (remainingSeconds <= 0) {
                swingTimer.stop();              // stop the timer
                if (onTimeUp != null) onTimeUp.run(); // trigger auto-submit
            }
        });
    }

    /** Starts the countdown */
    public void start() {
        swingTimer.start();
    }

    /** Stops the countdown (called when quiz is submitted manually) */
    public void stop() {
        swingTimer.stop();
    }

    /** Returns remaining time in seconds */
    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    /**
     * Returns time formatted as MM:SS for display in the timer label.
     * Example: 125 seconds → "02:05"
     */
    public String getFormattedTime() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    /** Returns true if the timer is currently running */
    public boolean isRunning() {
        return swingTimer.isRunning();
    }
}
