import java.util.Collections;
import java.util.List;

/**
 * QuizManager.java
 * 
 * BUSINESS LOGIC LAYER — Controls the flow of the quiz.
 * 
 * OOP Concepts Used:
 *   - Encapsulation: Internal quiz state (currentIndex, score, userAnswers)
 *     is private and only changed through controlled methods.
 *   - Single Responsibility: This class only manages quiz logic —
 *     no database code, no GUI code.
 *   - Aggregation: QuizManager "has-a" List of Question objects.
 * 
 * Responsibilities:
 *   - Load questions from DatabaseManager for the selected subject
 *   - Shuffle questions for randomness
 *   - Track which question the user is on (navigation)
 *   - Store user's answers
 *   - Calculate final score
 */
public class QuizManager {

    // ── Private State ─────────────────────────────────────────────────────────
    private List<Question> questions;   // all questions for this quiz
    private int   currentIndex;         // which question is shown right now
    private int   score;                // final score after submission
    private int[] userAnswers;          // stores user's answer for each question (-1 = unanswered)

    /**
     * Constructor — loads and shuffles questions for the given subject.
     * Called by QuizGUI when the user starts a quiz.
     */
    public QuizManager(String subject) {
        this.questions    = DatabaseManager.getQuestionsBySubject(subject);
        Collections.shuffle(this.questions); // randomize question order
        this.currentIndex = 0;
        this.score        = 0;

        // Initialize all answers as -1 (unanswered)
        this.userAnswers = new int[questions.size()];
        for (int i = 0; i < userAnswers.length; i++) {
            userAnswers[i] = -1;
        }
    }

    // ── Navigation Methods ────────────────────────────────────────────────────

    /** Returns the question currently being displayed */
    public Question getCurrentQuestion() {
        if (questions.isEmpty()) return null;
        return questions.get(currentIndex);
    }

    /** Move to the next question (if not already at the last) */
    public void next() {
        if (hasNext()) currentIndex++;
    }

    /** Move to the previous question (if not already at the first) */
    public void previous() {
        if (hasPrevious()) currentIndex--;
    }

    /** Jump to any question directly (used by the dot navigator in QuizGUI) */
    public void goTo(int index) {
        if (index >= 0 && index < questions.size()) {
            currentIndex = index;
        }
    }

    public boolean hasNext()     { return currentIndex < questions.size() - 1; }
    public boolean hasPrevious() { return currentIndex > 0; }

    // ── Answer Methods ────────────────────────────────────────────────────────

    /**
     * Records the user's answer for the current question.
     * optionNumber is 1, 2, 3, or 4.
     */
    public void recordAnswer(int optionNumber) {
        userAnswers[currentIndex] = optionNumber;
    }

    /** Returns the saved answer for the current question (-1 if unanswered) */
    public int getUserAnswerForCurrent() {
        return userAnswers[currentIndex];
    }

    /** Returns true if the question at the given index has been answered */
    public boolean isAnswered(int index) {
        return userAnswers[index] != -1;
    }

    /** Counts how many questions have been answered so far */
    public int getAnsweredCount() {
        int count = 0;
        for (int answer : userAnswers) {
            if (answer != -1) count++;
        }
        return count;
    }

    // ── Score Calculation ─────────────────────────────────────────────────────

    /**
     * Calculates the final score by comparing user answers to correct answers.
     * Called when the quiz is submitted.
     */
    public int calculateScore() {
        score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == questions.get(i).getCorrectOption()) {
                score++;
            }
        }
        return score;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int            getCurrentIndex()   { return currentIndex; }
    public int            getTotalQuestions() { return questions.size(); }
    public int            getScore()          { return score; }
    public List<Question> getQuestions()      { return questions; }
    public int[]          getUserAnswers()    { return userAnswers; }
}
