package com.expensesplitter;

import java.util.Locale;
import java.util.Objects;

/**
 * Represents a single settlement payment from one participant to another.
 */
public class Settlement {
    private final String payer;
    private final String payee;
    private final double amount;

    /**
     * Creates a settlement record.
     *
     * @param payer  the participant who owes money
     * @param payee  the participant who receives money
     * @param amount the amount to be paid
     */
    public Settlement(String payer, String payee, double amount) {
        this.payer = Objects.requireNonNull(payer, "Payer cannot be null");
        this.payee = Objects.requireNonNull(payee, "Payee cannot be null");
        this.amount = amount;
    }

    public String getPayer() {
        return payer;
    }

    public String getPayee() {
        return payee;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s pays %s: $%.2f", payer, payee, amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Settlement)) {
            return false;
        }
        Settlement that = (Settlement) o;
        return Double.compare(that.amount, amount) == 0
                && payer.equals(that.payer)
                && payee.equals(that.payee);
    }

    @Override
    public int hashCode() {
        return Objects.hash(payer, payee, amount);
    }
}
