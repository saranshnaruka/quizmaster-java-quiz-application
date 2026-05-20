/**
 * Question.java
 * 
 * MODEL CLASS — Represents a single quiz question.
 * 
 * OOP Concepts Used:
 *   - Encapsulation: All fields are private; accessed only via public getters.
 *   - Constructor: Initializes all fields when a Question object is created.
 * 
 * This class acts as a data holder (POJO - Plain Old Java Object).
 * It is populated by DatabaseManager when loading questions from SQLite.
 */
public class Question {

    // Private fields — data is hidden from outside classes (Encapsulation)
    private int    questionId;
    private String subject;
    private String questionText;
    private String option1;
    private String option2;
    private String option3;
    private String option4;
    private int    correctOption; // 1, 2, 3, or 4

    /**
     * Constructor — called by DatabaseManager to create a Question object
     * from a database row.
     */
    public Question(int questionId, String subject, String questionText,
                    String option1, String option2, String option3,
                    String option4, int correctOption) {
        this.questionId    = questionId;
        this.subject       = subject;
        this.questionText  = questionText;
        this.option1       = option1;
        this.option2       = option2;
        this.option3       = option3;
        this.option4       = option4;
        this.correctOption = correctOption;
    }

    // ── Public Getters ────────────────────────────────────────────────────────
    // Getters allow read-only access to private fields from other classes.

    public int    getQuestionId()   { return questionId; }
    public String getSubject()      { return subject; }
    public String getQuestionText() { return questionText; }
    public String getOption1()      { return option1; }
    public String getOption2()      { return option2; }
    public String getOption3()      { return option3; }
    public String getOption4()      { return option4; }
    public int    getCorrectOption(){ return correctOption; }
}
