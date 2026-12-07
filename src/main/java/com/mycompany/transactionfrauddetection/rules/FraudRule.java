package com.mycompany.transactionfrauddetection.rules;

import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.Transaction;

public abstract class FraudRule {

    private final String ruleName;

    protected FraudRule(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRuleName() {
        return ruleName;
    }

    public abstract double evaluate(Transaction tx, Account acc);
}