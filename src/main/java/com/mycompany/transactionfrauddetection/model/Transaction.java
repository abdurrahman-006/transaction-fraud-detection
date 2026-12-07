package com.mycompany.transactionfrauddetection.model;

import java.time.LocalDateTime;

public class Transaction {

    private final String transactionId;
    private final String accountId;
    private final double amount;
    private final String location;
    private final LocalDateTime timestamp;
    private final String category;

    public Transaction(String transactionId, String accountId, double amount,
                       String location, LocalDateTime timestamp, String category) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.amount = amount;
        this.location = location;
        this.timestamp = timestamp;
        this.category = category;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountId() {
        return accountId;
    }

    public double getAmount() {
        return amount;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", accountId='" + accountId + '\'' +
                ", amount=" + amount +
                ", location='" + location + '\'' +
                ", timestamp=" + timestamp +
                ", category='" + category + '\'' +
                '}';
    }
}