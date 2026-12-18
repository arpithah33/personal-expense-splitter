package com.expensesplitter;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Personal Expense Splitter application.
 */
public class ExpenseSplitterApp {

    private final ExpenseCalculator calculator;
    private final Scanner scanner;

    public ExpenseSplitterApp(ExpenseCalculator calculator, Scanner scanner) {
        this.calculator = calculator;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            ExpenseSplitterApp app = new ExpenseSplitterApp(new ExpenseCalculator(), scanner);
            app.run();
        }
    }

    /**
     * Runs the interactive CLI workflow with input validation.
     */
    public void run() {
        System.out.println("========================================");
        System.out.println("       PERSONAL EXPENSE SPLITTER");
        System.out.println("========================================");

        int participantCount = readParticipantCount();
        List<String> participants = readParticipants(participantCount);
        double totalAmount = readTotalAmount();
        String payer = readPayer(participants);

        String report = calculator.generateSummaryReport(participants, totalAmount, payer);
        System.out.println(report);
    }

    private int readParticipantCount() {
        while (true) {
            System.out.print("Enter number of participants (minimum 2): ");
            String input = scanner.nextLine().trim();
            try {
                int count = Integer.parseInt(input);
                if (count < 2) {
                    System.out.println("Error: Please enter at least 2 participants.");
                    continue;
                }
                return count;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid whole number.");
            }
        }
    }

    private List<String> readParticipants(int count) {
        List<String> participants = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            while (true) {
                System.out.print("Enter name of participant " + i + ": ");
                String name = scanner.nextLine().trim();
                if (name.isEmpty()) {
                    System.out.println("Error: Participant name cannot be empty.");
                    continue;
                }
                if (containsIgnoreCase(participants, name)) {
                    System.out.println("Error: Duplicate name '" + name + "'. Please enter a unique name.");
                    continue;
                }
                participants.add(name);
                break;
            }
        }
        return participants;
    }

    private double readTotalAmount() {
        while (true) {
            System.out.print("Enter total expense amount ($): ");
            String input = scanner.nextLine().trim();
            try {
                double amount = Double.parseDouble(input);
                calculator.validateAmount(amount);
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid numeric amount.");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private String readPayer(List<String> participants) {
        while (true) {
            System.out.print("Enter the name of the person who paid: ");
            String payerInput = scanner.nextLine().trim();
            try {
                return calculator.resolvePayer(participants, payerInput);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private boolean containsIgnoreCase(List<String> list, String candidate) {
        for (String item : list) {
            if (item.equalsIgnoreCase(candidate)) {
                return true;
            }
        }
        return false;
    }
}
