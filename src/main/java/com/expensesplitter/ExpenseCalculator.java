package com.expensesplitter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class ExpenseCalculator {
    private static final int MINIMUM_PARTICIPANTS = 2;

    public List<String> validateParticipants(List<String> participants) {
        if (participants == null || participants.size() < MINIMUM_PARTICIPANTS) {
            throw new IllegalArgumentException("At least 2 participants are required.");
        }
        List<String> cleaned = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String name : participants) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Participant name cannot be empty.");
            }
            String trimmed = name.trim();
            if (!seen.add(trimmed.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Duplicate participant name: " + trimmed);
            }
            cleaned.add(trimmed);
        }
        return cleaned;
    }

    public void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than zero.");
        }
    }

    public String resolvePayer(List<String> participants, String payer) {
        List<String> valid = validateParticipants(participants);
        if (payer == null || payer.trim().isEmpty()) {
            throw new IllegalArgumentException("Payer name cannot be empty.");
        }
        for (String name : valid) {
            if (name.equalsIgnoreCase(payer.trim())) return name;
        }
        throw new IllegalArgumentException("Payer must be one of the participants.");
    }

    public double calculateEqualShare(double total, int count) {
        validateAmount(total);
        if (count < MINIMUM_PARTICIPANTS) throw new IllegalArgumentException("At least 2 participants are required.");
        return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP).doubleValue();
    }

    public List<Settlement> calculateSettlements(List<String> participants, double total, String payer) {
        List<String> valid = validateParticipants(participants);
        validateAmount(total);
        String canonicalPayer = resolvePayer(valid, payer);
        double share = calculateEqualShare(total, valid.size());
        List<Settlement> result = new ArrayList<>();
        for (String person : valid) {
            if (!person.equals(canonicalPayer)) result.add(new Settlement(person, canonicalPayer, share));
        }
        return result;
    }
}
