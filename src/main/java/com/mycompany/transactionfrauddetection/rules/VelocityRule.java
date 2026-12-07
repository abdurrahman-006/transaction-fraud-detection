package com.mycompany.transactionfrauddetection.rules;

import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.Transaction;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class VelocityRule extends FraudRule {

    private final long windowMinutes;
    private final int maxTransactionsInWindow;
    private final double riskPoints;

    public VelocityRule() {
        this(15L, 3, 40.0);
    }

    public VelocityRule(long windowMinutes, int maxTransactionsInWindow, double riskPoints) {
        super("VelocityRule");
        this.windowMinutes = windowMinutes;
        this.maxTransactionsInWindow = maxTransactionsInWindow;
        this.riskPoints = riskPoints;
    }

    @Override
    public double evaluate(Transaction tx, Account acc) {
        if (tx == null || acc == null || tx.getTimestamp() == null) {
            return 0.0;
        }

        List<Transaction> recent = acc.getRecentTransactions();
        if (recent == null || recent.isEmpty()) {
            return 0.0;
        }

        LocalDateTime currentTime = tx.getTimestamp();
        int countInWindow = 0;

        for (Transaction pastTx : recent) {
            if (pastTx == null || pastTx.getTimestamp() == null) {
                continue;
            }
            Duration diff = Duration.between(pastTx.getTimestamp(), currentTime);
            long minutesApart = Math.abs(diff.toMinutes());
            if (minutesApart <= windowMinutes) {
                countInWindow++;
            }
        }

        if (countInWindow >= maxTransactionsInWindow) {
            return riskPoints;
        }
        return 0.0;
    }
}