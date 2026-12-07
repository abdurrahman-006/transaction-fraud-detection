package com.mycompany.transactionfrauddetection.service;

import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.FraudAlert;
import com.mycompany.transactionfrauddetection.model.Transaction;
import com.mycompany.transactionfrauddetection.rules.FraudRule;
import java.util.ArrayList;
import java.util.List;

public class FraudDetectionEngine {

    private final List<FraudRule> rules;

    public FraudDetectionEngine() {
        this.rules = new ArrayList<>();
    }

    public FraudDetectionEngine(List<FraudRule> rules) {
        this.rules = (rules != null) ? new ArrayList<>(rules) : new ArrayList<>();
    }

    public void addRule(FraudRule rule) {
        if (rule != null) {
            rules.add(rule);
        }
    }

    public FraudAlert evaluateTransaction(Transaction tx, Account acc) {
        double totalScore = 0.0;
        List<String> reasons = new ArrayList<>();

        for (FraudRule rule : rules) {
            double score = rule.evaluate(tx, acc);
            if (score > 0) {
                totalScore += score;
                reasons.add(rule.getClass().getSimpleName() + " (+" + score + ")");
            }
        }

        FraudAlert.Severity severity = resolveSeverity(totalScore);
        String combinedReason = reasons.isEmpty() ? "No rule triggered" : String.join(", ", reasons);

        return new FraudAlert(
                tx.getTransactionId(),
                totalScore,
                combinedReason,
                severity
        );
    }

    public List<FraudAlert> evaluateAll(List<Transaction> transactions, List<Account> accounts) {
        List<FraudAlert> alerts = new ArrayList<>();
        if (transactions == null) {
            return alerts;
        }

        for (Transaction tx : transactions) {
            Account matchedAccount = findAccountById(accounts, tx.getAccountId());
            FraudAlert alert = evaluateTransaction(tx, matchedAccount);
            if (alert.getRiskScore() > 0) {
                alerts.add(alert);
            }
            if (matchedAccount != null) {
                matchedAccount.addRecentTransaction(tx);
            }
        }
        return alerts;
    }

    private FraudAlert.Severity resolveSeverity(double riskScore) {
        if (riskScore >= 70.0) {
            return FraudAlert.Severity.HIGH;
        } else if (riskScore >= 40.0) {
            return FraudAlert.Severity.MEDIUM;
        } else {
            return FraudAlert.Severity.LOW;
        }
    }

    private Account findAccountById(List<Account> accounts, String accountId) {
        if (accounts == null || accountId == null) {
            return null;
        }
        for (Account acc : accounts) {
            if (accountId.equals(acc.getAccountId())) {
                return acc;
            }
        }
        return null;
    }
}