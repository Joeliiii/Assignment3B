import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.*;

/**
 * Tests for GradeBook.
 *
 * <p>Author: Your Name (you@school.edu)
 * Course: CS 483 - Assignment 3A/3B
 * Date: 2025-10-20
 *
 * <p>These tests are written “bug-first”: each test documents an intended behavior
 * and originally revealed a specific bug in the provided code. After fixes, all tests pass.
 */
public class GradeBookTest {

    private GradeBook gb;

    @BeforeEach
    void setup() {
        gb = new GradeBook();
        // common weights for many tests
        gb.setAssignmentWeight("HW", 0.2);
        gb.setAssignmentWeight("Quiz", 0.3);
        gb.setAssignmentWeight("Exam", 0.5);
    }

    @Test
    @DisplayName("Bug #4 + #5 + #7: Calculate final grade safely with missing student/assignments and weight normalization")
    void testCalculateFinalGradeNormalizationAndMissingHandling() {
        // Missing student -> 0.0 (Bug #4)
        assertEquals(0.0, gb.calculateFinalGrade("NoOne"));

        // Add only HW=100, others missing -> should be (100*0.2)/(0.2+0.3+0.5)=20/1=20
        gb.addStudentGrade("Ann", "HW", 100.0);
        assertEquals(20.0, gb.calculateFinalGrade("Ann"));

        // Now add Quiz=80, Exam=90: (100*.2 + 80*.3 + 90*.5) / 1.0 = (20 + 24 + 45) = 89
        gb.addStudentGrade("Ann", "Quiz", 80.0);
        gb.addStudentGrade("Ann", "Exam", 90.0);
        assertEquals(89.0, gb.calculateFinalGrade("Ann"));
    }

    @Test
    @DisplayName("Bug #1: Do not skip last assignment (all weights should be included)")
    void testNoOffByOneSkippingLastAssignment() {
        GradeBook g = new GradeBook();
        g.setAssignmentWeight("A1", 1.0);
        g.setAssignmentWeight("A2", 1.0); // would be skipped in buggy code

        g.addStudentGrade("Bob", "A1", 100.0);
        g.addStudentGrade("Bob", "A2", 0.0);

        // (100*1 + 0*1) / 2 = 50
        assertEquals(50.0, g.calculateFinalGrade("Bob"));
    }

    @Test
    @DisplayName("Bug #2: Final grade should be rounded, not truncated")
    void testRoundingNotTruncation() {
        GradeBook g = new GradeBook();
        g.setAssignmentWeight("Only", 1.0);
        g.addStudentGrade("C", "Only", 89.6);
        assertEquals(89.6, g.calculateFinalGrade("C"));
    }

    @Test
    @DisplayName("Bug #3: Letter grade thresholds inclusive (>=)")
    void testLetterGradeBoundariesInclusive() {
        GradeBook g = new GradeBook();
        g.setAssignmentWeight("Only", 1.0);

        g.addStudentGrade("S1", "Only", 90.0);
        assertEquals("A", g.getLetterGrade("S1"));

        g.addStudentGrade("S2", "Only", 80.0);
        assertEquals("B", g.getLetterGrade("S2"));

        g.addStudentGrade("S3", "Only", 70.0);
        assertEquals("C", g.getLetterGrade("S3"));

        g.addStudentGrade("S4", "Only", 60.0);
        assertEquals("D", g.getLetterGrade("S4"));

        g.addStudentGrade("S5", "Only", 59.9);
        assertEquals("F", g.getLetterGrade("S5"));
    }

    @Test
    @DisplayName("Bug #6 + #9: Removing a student should remove cache and use proper String equality")
    void testRemoveStudentClearsCacheAndUsesEquals() {
        GradeBook g = new GradeBook();
        g.setAssignmentWeight("Only", 1.0);
        g.addStudentGrade("Donna", "Only", 100.0);

        // prime cache
        assertEquals(100.0, g.calculateFinalGrade("Donna"));

        // Remove via a new String instance (would fail with '==' in buggy code)
        g.removeStudentFromGradebook(new String("Donna"));
        assertFalse(g.isStudentEnrolled("Donna"));

        // Re-add Donna; ensure cache isn't stuck
        g.addStudentGrade("Donna", "Only", 50.0);
        assertEquals(50.0, g.calculateFinalGrade("Donna"));
    }

    @Test
    @DisplayName("Bug #8: Reject invalid scores")
    void testRejectInvalidScores() {
        assertThrows(IllegalArgumentException.class,
            () -> gb.addStudentGrade("Eve", "HW", -1.0));
        assertThrows(IllegalArgumentException.class,
            () -> gb.addStudentGrade("Eve", "HW", 101.0));
        assertDoesNotThrow(() -> gb.addStudentGrade("Eve", "HW", 0.0));
    }

    @Test
    @DisplayName("generateAllFinalGrades returns a map of computed grades")
    void testGenerateAllFinalGrades() {
        gb.addStudentGrade("A", "HW", 100.0);
        gb.addStudentGrade("B", "Quiz", 100.0);
        Map<String, Double> result = gb.generateAllFinalGrades();
        assertTrue(result.containsKey("A"));
        assertTrue(result.containsKey("B"));
        // A: only HW 100 -> 100*.2 / 1.0 = 20
        assertEquals(20.0, result.get("A"));
    }
}
