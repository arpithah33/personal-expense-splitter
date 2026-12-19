package com.expensesplitter;

import java.util.Objects;

public class Settlement {
    private final String payer;
    private final String payee;
    private final double amount;

    public Settlement(String payer, String payee, double amount) {
        this.payer = Objects.requireNonNull(payer);
        this.payee = Objects.requireNonNull(payee);
        this.amount = amount;
    }
    public String getPayer() { return payer; }
    public String getPayee() { return payee; }
    public double getAmount() { return amount; }
}
