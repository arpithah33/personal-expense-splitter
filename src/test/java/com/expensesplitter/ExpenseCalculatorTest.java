package com.expensesplitter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ExpenseCalculator}.
 */
class ExpenseCalculatorTest {

    private ExpenseCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ExpenseCalculator();
    }

    @Test
    void testCalculateEqualShareExactDivision() {
        double share = calculator.calculateEqualShare(120.0, 4);
        assertEquals(30.00, share, 0.001);
    }

    @Test
    void testCalculateEqualShareWithRounding() {
        double share = calculator.calculateEqualShare(100.0, 3);
        assertEquals(33.33, share, 0.001);
    }

    @Test
    void testCalculateAmountsOwed() {
        List<String> participants = Arrays.asList("Alice", "Bob", "Charlie");
        Map<String, Double> owed = calculator.calculateAmountsOwed(participants, 90.0, "Alice");

        assertEquals(0.00, owed.get("Alice"), 0.001);
        assertEquals(30.00, owed.get("Bob"), 0.001);
        assertEquals(30.00, owed.get("Charlie"), 0.001);
    }

    @Test
    void testCalculateSettlements() {
        List<String> participants = Arrays.asList("Alice", "Bob", "Charlie");
        List<Settlement> settlements = calculator.calculateSettlements(participants, 90.0, "Alice");

        assertEquals(2, settlements.size());
        assertEquals(new Settlement("Bob", "Alice", 30.00), settlements.get(0));
        assertEquals(new Settlement("Charlie", "Alice", 30.00), settlements.get(1));
    }

    @Test
    void testCaseInsensitivePayerAndTrimmedNames() {
        List<String> participants = Arrays.asList(" Alice ", "Bob");
        List<Settlement> settlements = calculator.calculateSettlements(participants, 50.0, "alice");

        assertEquals(1, settlements.size());
        assertEquals("Bob", settlements.get(0).getPayer());
        assertEquals("Alice", settlements.get(0).getPayee());
        assertEquals(25.00, settlements.get(0).getAmount(), 0.001);
    }

    @Test
    void testNegativeAmountThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.validateAmount(-25.50)
        );
        assertTrue(exception.getMessage().contains("greater than zero"));
    }

    @Test
    void testZeroAmountThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.validateAmount(0.0));
    }

    @Test
    void testInvalidParticipantCountThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.validateParticipants(Collections.singletonList("Alice"))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.validateParticipants(Collections.emptyList())
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateEqualShare(100.0, 1)
        );
    }

    @Test
    void testEmptyParticipantNameThrowsException() {
        List<String> participants = Arrays.asList("Alice", "   ");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.validateParticipants(participants)
        );
        assertTrue(exception.getMessage().contains("cannot be empty"));
    }

    @Test
    void testDuplicateParticipantNameThrowsException() {
        List<String> participants = Arrays.asList("Alice", "alice");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.validateParticipants(participants)
        );
        assertTrue(exception.getMessage().contains("Duplicate"));
    }

    @Test
    void testUnknownPayerThrowsException() {
        List<String> participants = Arrays.asList("Alice", "Bob");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.resolvePayer(participants, "Charlie")
        );
        assertTrue(exception.getMessage().contains("must be one of the participants"));
    }

    @Test
    void testEmptyPayerThrowsException() {
        List<String> participants = Arrays.asList("Alice", "Bob");
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.resolvePayer(participants, " ")
        );
    }

    @Test
    void testGenerateSummaryReportContainsKeySections() {
        List<String> participants = Arrays.asList("Alice", "Bob", "Charlie");
        String report = calculator.generateSummaryReport(participants, 120.0, "Bob");

        assertTrue(report.contains("EXPENSE SUMMARY REPORT"));
        assertTrue(report.contains("Total Expense      : $120.00"));
        assertTrue(report.contains("Paid By            : Bob"));
        assertTrue(report.contains("Equal Share/Person : $40.00"));
        assertTrue(report.contains("Alice should pay Bob $40.00"));
        assertTrue(report.contains("Charlie should pay Bob $40.00"));
    }
}
