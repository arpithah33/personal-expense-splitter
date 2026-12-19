package com.expensesplitter;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExpenseCalculatorTest {
    private final ExpenseCalculator calculator = new ExpenseCalculator();

    @Test void splitsExpenseEqually() {
        assertEquals(300.00, calculator.calculateEqualShare(900, 3), 0.001);
    }
    @Test void createsSettlementForEveryoneExceptPayer() {
        List<Settlement> result = calculator.calculateSettlements(List.of("Asha","Rahul","Kiran"),900,"Asha");
        assertEquals(2, result.size());
        assertEquals("Rahul", result.get(0).getPayer());
        assertEquals("Asha", result.get(0).getPayee());
        assertEquals(300, result.get(0).getAmount(), 0.001);
    }
    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> calculator.validateAmount(-10));
    }
    @Test void rejectsZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> calculator.validateAmount(0));
    }
    @Test void rejectsTooFewParticipants() {
        assertThrows(IllegalArgumentException.class, () -> calculator.validateParticipants(List.of("Asha")));
    }
    @Test void rejectsBlankNames() {
        assertThrows(IllegalArgumentException.class, () -> calculator.validateParticipants(List.of("Asha"," ")));
    }
    @Test void rejectsDuplicateNamesIgnoringCase() {
        assertThrows(IllegalArgumentException.class, () -> calculator.validateParticipants(List.of("Asha","asha")));
    }
    @Test void rejectsUnknownPayer() {
        assertThrows(IllegalArgumentException.class, () -> calculator.resolvePayer(List.of("Asha","Rahul"),"Kiran"));
    }
    @Test void acceptsPayerIgnoringCase() {
        assertEquals("Asha", calculator.resolvePayer(List.of("Asha","Rahul"),"asha"));
    }
    @Test void roundsShareToTwoDecimalPlaces() {
        assertEquals(33.33, calculator.calculateEqualShare(100,3),0.001);
    }
}
