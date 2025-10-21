import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

/**
 * Tests for StudentRecord.
 *
 * <p>Author: Your Name (you@school.edu)
 * Date: 2025-10-20
 *
 * <p>Covers:
 * - Adding and retrieving assignment scores
 * - Reset functionality (Bug #10)
 * - Immutable view of assignment scores
 * - Constructor validation for null/blank names
 * - getStudentName() getter
 */
public class StudentRecordTest {

    /**
     * Tests adding and retrieving scores, as well as invalid inputs.
     */
    @Test
    @DisplayName("Add and retrieve assignment scores with validation")
    void testAddAndGetScore() {
        StudentRecord sr = new StudentRecord("Test");
        sr.addAssignmentScore("A1", 95.0);

        // should retrieve correct score
        assertEquals(95.0, sr.getAssignmentScore("A1"));

        // missing assignment returns null
        assertNull(sr.getAssignmentScore("Missing"));

        // invalid inputs
        assertThrows(IllegalArgumentException.class, () -> sr.addAssignmentScore("", 10.0));
        assertThrows(IllegalArgumentException.class, () -> sr.addAssignmentScore("X", -0.1));
        assertThrows(IllegalArgumentException.class, () -> sr.addAssignmentScore("X", 100.1));
    }

    /**
     * Ensures reset() clears all scores — fixes Bug #10.
     */
    @Test
    @DisplayName("reset() clears all assignment scores (Bug #10)")
    void testResetClearsScores_Bug10() {
        StudentRecord sr = new StudentRecord("Test");
        sr.addAssignmentScore("A1", 50.0);
        assertEquals(1, sr.getAllAssignmentScores().size());
        sr.reset();
        assertEquals(0, sr.getAllAssignmentScores().size());
    }

    /**
     * Ensures getAllAssignmentScores() returns an immutable view.
     */
    @Test
    @DisplayName("getAllAssignmentScores() returns immutable map")
    void testImmutableView() {
        StudentRecord sr = new StudentRecord("Alice");
        sr.addAssignmentScore("A1", 99.0);
        assertThrows(UnsupportedOperationException.class, () -> {
            sr.getAllAssignmentScores().put("A2", 100.0);
        });
    }

    /**
     * Covers constructor validation for null or blank names.
     * Lines:
     * if (studentName == null || studentName.isBlank()) { throw ... }
     */
    @Test
    @DisplayName("Constructor rejects null and blank student names")
    void testConstructorRejectsNullOrBlankStudentName() {
        // null
        assertThrows(IllegalArgumentException.class, () -> new StudentRecord(null));

        // empty string
        assertThrows(IllegalArgumentException.class, () -> new StudentRecord(""));

        // whitespace-only
        assertThrows(IllegalArgumentException.class, () -> new StudentRecord("   "));
        assertThrows(IllegalArgumentException.class, () -> new StudentRecord("\t\n"));
    }

    /**
     * Covers the simple getter for studentName.
     */
    @Test
    @DisplayName("getStudentName() returns provided name")
    void testGetStudentNameReturnsProvidedName() {
        StudentRecord sr = new StudentRecord("Alice Smith");
        assertEquals("Alice Smith", sr.getStudentName());
    }
}
