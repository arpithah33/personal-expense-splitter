package com.expensesplitter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Core business logic for validating group expense inputs, splitting costs equally,
 * calculating individual amounts owed, and generating settlement reports.
 */
public class ExpenseCalculator {

    private static final int MINIMUM_PARTICIPANTS = 2;

    /**
     * Validates and normalizes the list of participant names.
     *
     * @param participants raw list of participant names
     * @return trimmed list of unique participant names
     * @throws IllegalArgumentException if the list has fewer than 2 participants,
     *                                  contains empty names, or has duplicate names
     */
    public List<String> validateParticipants(List<String> participants) {
        if (participants == null || participants.size() < MINIMUM_PARTICIPANTS) {
            throw new IllegalArgumentException(
                    "At least " + MINIMUM_PARTICIPANTS + " participants are required.");
        }

        List<String> cleaned = new ArrayList<>();
        Set<String> seenLowercase = new HashSet<>();

        for (String name : participants) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Participant name cannot be empty.");
            }
            String trimmed = name.trim();
            String key = trimmed.toLowerCase(Locale.ROOT);
            if (!seenLowercase.add(key)) {
                throw new IllegalArgumentException("Duplicate participant name: " + trimmed);
            }
            cleaned.add(trimmed);
        }

        return cleaned;
    }

    /**
     * Validates that the expense amount is a finite positive number.
     *
     * @param amount total expense amount
     * @throws IllegalArgumentException if the amount is zero, negative, NaN, or infinite
     */
    public void validateAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than zero.");
        }
    }

    /**
     * Validates that the payer exists in the participant list (case-insensitive)
     * and returns the matching canonical name.
     *
     * @param participants validated list of participants
     * @param payer        name of the person who paid
     * @return canonical participant name matching the payer
     * @throws IllegalArgumentException if the payer is blank or not in the participant list
     */
    public String resolvePayer(List<String> participants, String payer) {
        List<String> validated = validateParticipants(participants);
        if (payer == null || payer.trim().isEmpty()) {
            throw new IllegalArgumentException("Payer name cannot be empty.");
        }

        String trimmedPayer = payer.trim();
        for (String participant : validated) {
            if (participant.equalsIgnoreCase(trimmedPayer)) {
                return participant;
            }
        }

        throw new IllegalArgumentException(
                "Payer '" + trimmedPayer + "' must be one of the participants.");
    }

    /**
     * Divides the total expense equally among all participants, rounded to 2 decimal places.
     *
     * @param totalAmount      total group expense
     * @param participantCount number of participants
     * @return equal share per participant
     */
    public double calculateEqualShare(double totalAmount, int participantCount) {
        validateAmount(totalAmount);
        if (participantCount < MINIMUM_PARTICIPANTS) {
            throw new IllegalArgumentException(
                    "Participant count must be at least " + MINIMUM_PARTICIPANTS + ".");
        }

        return BigDecimal.valueOf(totalAmount)
                .divide(BigDecimal.valueOf(participantCount), 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * Calculates how much each participant owes. The payer owes 0.00, while every other
     * participant owes one equal share.
     *
     * @param participants list of participant names
     * @param totalAmount  total expense amount
     * @param payer        name of the participant who paid
     * @return ordered map of participant name to amount owed
     */
    public Map<String, Double> calculateAmountsOwed(
            List<String> participants, double totalAmount, String payer) {
        List<String> validParticipants = validateParticipants(participants);
        validateAmount(totalAmount);
        String canonicalPayer = resolvePayer(validParticipants, payer);

        double share = calculateEqualShare(totalAmount, validParticipants.size());
        Map<String, Double> amountsOwed = new LinkedHashMap<>();

        for (String participant : validParticipants) {
            amountsOwed.put(participant, participant.equals(canonicalPayer) ? 0.0 : share);
        }
        return amountsOwed;
    }

    /**
     * Generates the list of settlement payments needed so every non-payer settles
     * their share with the person who paid.
     *
     * @param participants list of participant names
     * @param totalAmount  total expense amount
     * @param payer        name of the participant who paid
     * @return list of settlement instructions
     */
    public List<Settlement> calculateSettlements(
            List<String> participants, double totalAmount, String payer) {
        List<String> validParticipants = validateParticipants(participants);
        validateAmount(totalAmount);
        String canonicalPayer = resolvePayer(validParticipants, payer);

        double share = calculateEqualShare(totalAmount, validParticipants.size());
        List<Settlement> settlements = new ArrayList<>();

        for (String participant : validParticipants) {
            if (!participant.equals(canonicalPayer)) {
                settlements.add(new Settlement(participant, canonicalPayer, share));
            }
        }
        return settlements;
    }

    /**
     * Builds a formatted expense summary and settlement report.
     *
     * @param participants list of participant names
     * @param totalAmount  total expense amount
     * @param payer        name of the participant who paid
     * @return formatted multi-line report string
     */
    public String generateSummaryReport(
            List<String> participants, double totalAmount, String payer) {
        List<String> validParticipants = validateParticipants(participants);
        validateAmount(totalAmount);
        String canonicalPayer = resolvePayer(validParticipants, payer);

        double share = calculateEqualShare(totalAmount, validParticipants.size());
        Map<String, Double> amountsOwed =
                calculateAmountsOwed(validParticipants, totalAmount, canonicalPayer);
        List<Settlement> settlements =
                calculateSettlements(validParticipants, totalAmount, canonicalPayer);

        StringBuilder report = new StringBuilder();
        report.append("\n========================================\n");
        report.append("        EXPENSE SUMMARY REPORT\n");
        report.append("========================================\n");
        report.append(String.format(Locale.US, "Total Expense      : $%.2f%n", totalAmount));
        report.append(String.format("Paid By            : %s%n", canonicalPayer));
        report.append(String.format("Participants (%d)   : %s%n",
                validParticipants.size(), String.join(", ", validParticipants)));
        report.append(String.format(Locale.US, "Equal Share/Person : $%.2f%n", share));

        report.append("\n--- Amount Owed By Each Participant ---\n");
        for (Map.Entry<String, Double> entry : amountsOwed.entrySet()) {
            String name = entry.getKey();
            double owed = entry.getValue();
            if (name.equals(canonicalPayer)) {
                report.append(String.format(Locale.US,
                        "%-18s : $%.2f (Paid the total bill)%n", name, owed));
            } else {
                report.append(String.format(Locale.US, "%-18s : $%.2f%n", name, owed));
            }
        }

        report.append("\n--- Settlement Report (Who Pays Whom) ---\n");
        for (Settlement settlement : settlements) {
            report.append(String.format(Locale.US, "%s should pay %s $%.2f%n",
                    settlement.getPayer(), settlement.getPayee(), settlement.getAmount()));
        }
        report.append("========================================\n");

        return report.toString();
    }
}
