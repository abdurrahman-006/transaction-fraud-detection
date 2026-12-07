package com.mycompany.transactionfrauddetection.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {

    private final String accountId;
    private final String holderName;
    private final String homeLocation;
    private final double dailyLimit;
    private final List<Transaction> recentTransactions;

    public Account(String accountId,
            String holderName,
            String homeLocation,
            double dailyLimit) {

        this.accountId = accountId;
        this.holderName = holderName;
        this.homeLocation = homeLocation;
        this.dailyLimit = dailyLimit;
        this.recentTransactions = new ArrayList<>();
    }

    public Account(String accountId,
            String holderName,
            String homeLocation,
            double dailyLimit,
            List<Transaction> recentTransactions) {

        this.accountId = accountId;
        this.holderName = holderName;
        this.homeLocation = homeLocation;
        this.dailyLimit = dailyLimit;
        this.recentTransactions = (recentTransactions != null)
                ? new ArrayList<>(recentTransactions)
                : new ArrayList<>();
    }

    public String getAccountId() {
        return accountId;
    }

    public String getHolderName() {
        return holderName;
    }

    public String getHomeLocation() {
        return homeLocation;
    }

    public double getDailyLimit() {
        return dailyLimit;
    }

    public List<Transaction> getRecentTransactions() {
        return Collections.unmodifiableList(recentTransactions);
    }

    public void addRecentTransaction(Transaction transaction) {
        if (transaction != null) {
            recentTransactions.add(transaction);
        }
    }
}