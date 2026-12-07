package com.mycompany.transactionfrauddetection.rules;

import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.Transaction;

public class HighAmountRule extends FraudRule {

    private final double defaultThreshold;
    private final double riskPoints;

    public HighAmountRule() {
        this(50000.0, 45.0);
    }

    public HighAmountRule(double defaultThreshold, double riskPoints) {
        super("HighAmountRule");
        this.defaultThreshold = defaultThreshold;
        this.riskPoints = riskPoints;
    }

    @Override
    public double evaluate(Transaction tx, Account acc) {
        if (tx == null) {
            return 0.0;
        }

        double limitToCheck = (acc != null && acc.getDailyLimit() > 0)
                ? acc.getDailyLimit()
                : defaultThreshold;

        if (tx.getAmount() > limitToCheck) {
            return riskPoints;
        }

        return 0.0;
    }
}