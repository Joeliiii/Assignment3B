import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents an individual student's set of grades.
 * CS 483 - Assignment 3A-3B (Bug Hunt)
 *
 * <p>Fixed:
 * - Adds reset() to avoid stale data across runs (Bug #10)
 * - Keeps API consistent and provides defensive copies
 *
 * @author You
 * @version 1.1 10/20/2025
 */
public class StudentRecord {

    private final String studentName;
    private final Map<String, Double> assignmentScores;

    public StudentRecord(String studentName) {
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("studentName must be non-blank");
        }
        this.studentName = studentName;
        this.assignmentScores = new HashMap<>();
    }

    /** Adds or updates a score for an assignment in [0,100]. */
    public void addAssignmentScore(String assignmentName, double score) {
        if (assignmentName == null || assignmentName.isBlank()) {
            throw new IllegalArgumentException("assignmentName must be non-blank");
        }
        if (Double.isNaN(score) || score < 0.0 || score > 100.0) {
            throw new IllegalArgumentException("Score must be in [0,100]");
        }
        assignmentScores.put(assignmentName, score);
    }

    /**
     * Returns the score for an assignment or null if missing.
     */
    public Double getAssignmentScore(String assignmentName) {
        return assignmentName == null ? null : assignmentScores.get(assignmentName);
    }

    /**
     * Immutable view of scores to prevent outside mutation.
     */
    public Map<String, Double> getAllAssignmentScores() {
        return Collections.unmodifiableMap(assignmentScores);
    }

    public String getStudentName() {
        return studentName;
    }

    /** Fix Bug #10: Provide a clear/reset for re-use in tests or multiple runs. */
    public void reset() {
        assignmentScores.clear();
    }
}
