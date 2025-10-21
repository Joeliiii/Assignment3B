import java.util.HashMap;
import java.util.Map;

/**
 * Our gradebook system that calculates final grades and letter grades for students.
 * CS 483 - Assignment 3A-3B (Bug Hunt)
 *
 * <p>Fixed version:
 * - Validates scores (Bug #8)
 * - Handles missing students (Bug #4)
 * - Correctly iterates all assignments (Bug #1)
 * - Missing assignment counts as zero (Bug #5)
 * - Normalizes by total weight (Bug #7)
 * - Proper rounding (Bug #2)
 * - Grade cutoffs inclusive (Bug #3)
 * - Proper removal + cache invalidation (Bug #6, #9)
 * - API consistency with StudentRecord (aligns add/get methods)
 *
 * @author Joel Robinson
 * @version 1.1 10/20/2025
 */
public class GradeBook {

    private final Map<String, StudentRecord> allStudents;
    private final Map<String, Double> assignmentWeights;
    private final Map<String, Double> gradeCache;

    public GradeBook() {
        allStudents = new HashMap<>();
        assignmentWeights = new HashMap<>();
        gradeCache = new HashMap<>();
    }

    /**
     * Adds/updates a student's score for an assignment.
     * @param studentName student id/name
     * @param assignment assignment name
     * @param score score in [0,100]
     * @throws IllegalArgumentException if score is out of range
     */
    public void addStudentGrade(String studentName, String assignment, double score) {
        // Fix Bug #8: prevent negative or >100 scores
        if (Double.isNaN(score) || score < 0.0 || score > 100.0) {
            throw new IllegalArgumentException("Score must be in [0,100]");
        }
        allStudents.computeIfAbsent(studentName, StudentRecord::new)
                   // align API with StudentRecord
                   .addAssignmentScore(assignment, score);
        // clear cache for this student
        gradeCache.remove(studentName);
    }

    /**
     * Sets the weight for an assignment. Weight can be any non-negative number;
     * total normalization is handled during calculation.
     */
    public void setAssignmentWeight(String assignment, double weight) {
        if (Double.isNaN(weight) || weight < 0.0) {
            throw new IllegalArgumentException("Weight must be non-negative");
        }
        assignmentWeights.put(assignment, weight);
        // All cached grades now stale
        gradeCache.clear();
    }

    /**
     * Calculates a student's final numeric grade with weight normalization.
     * Missing assignments are treated as zero (Bug #5 fix).
     */
    public double calculateFinalGrade(String studentName) {
        // Fix Bug #4: handle missing record gracefully
        StudentRecord student = allStudents.get(studentName);
        if (student == null) return 0.0;

        // Fix Bug #6: return cached only if present AND still valid
        Double cached = gradeCache.get(studentName);
        if (cached != null) return cached;

        double totalWeightedPoints = 0.0;
        double weightTotal = 0.0;

        // Fix Bug #1: iterate ALL assignments; do not skip last
        for (Map.Entry<String, Double> e : assignmentWeights.entrySet()) {
            String assignmentName = e.getKey();
            double weight = e.getValue();
            weightTotal += weight;

            Double score = student.getAssignmentScore(assignmentName);
            // Fix Bug #5: missing assignment -> zero
            double s = (score == null ? 0.0 : score);
            totalWeightedPoints += s * weight;
        }

        // Fix Bug #7: normalize if total weight > 0
        double finalGrade = (weightTotal > 0.0) ? (totalWeightedPoints / weightTotal) : 0.0;

        // Fix Bug #2: round instead of truncate
        finalGrade = Math.round(finalGrade * 100.0) / 100.0; // keep 2 decimals

        gradeCache.put(studentName, finalGrade);
        return finalGrade;
    }

    /**
     * Returns letter grade with inclusive boundaries (Bug #3 fix).
     */
    public String getLetterGrade(String studentName) {
        double g = calculateFinalGrade(studentName);
        if (g >= 90.0) return "A";
        if (g >= 80.0) return "B";
        if (g >= 70.0) return "C";
        if (g >= 60.0) return "D";
        return "F";
    }

    /**
     * Removes a student and invalidates their cache entry.
     * Fixes Bug #9 (String equality) and Bug #6 (cache not cleared).
     */
    public void removeStudentFromGradebook(String studentName) {
        if (studentName == null) return;
        // remove by key directly
        allStudents.remove(studentName);
        gradeCache.remove(studentName);
    }

    public Map<String, Double> generateAllFinalGrades() {
        Map<String, Double> finalGrades = new HashMap<>();
        for (String student : allStudents.keySet()) {
            finalGrades.put(student, calculateFinalGrade(student));
        }
        return finalGrades;
    }

    public boolean isStudentEnrolled(String studentName) {
        return allStudents.containsKey(studentName);
    }
}
