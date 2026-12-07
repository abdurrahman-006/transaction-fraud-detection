package com.mycompany.transactionfrauddetection.rules;

import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.Transaction;
import java.util.List;

public class LocationMismatchRule extends FraudRule {

    private final double riskPoints;

    public LocationMismatchRule() {
        this(35.0);
    }

    public LocationMismatchRule(double riskPoints) {
        super("LocationMismatchRule");
        this.riskPoints = riskPoints;
    }

    @Override
    public double evaluate(Transaction tx, Account acc) {
        if (tx == null || acc == null) {
            return 0.0;
        }

        String txLocation = tx.getLocation();
        if (txLocation == null || txLocation.isBlank()) {
            return 0.0;
        }

        String homeLocation = acc.getHomeLocation();
        if (homeLocation != null && !homeLocation.isBlank()
                && !homeLocation.equalsIgnoreCase(txLocation.trim())) {
            return riskPoints;
        }

        List<Transaction> recent = acc.getRecentTransactions();
        if (recent != null && !recent.isEmpty()) {
            Transaction lastTx = recent.get(recent.size() - 1);
            String lastLocation = (lastTx != null) ? lastTx.getLocation() : null;
            if (lastLocation != null && !lastLocation.isBlank()
                    && !lastLocation.equalsIgnoreCase(txLocation.trim())) {
                return riskPoints;
            }
        }

        return 0.0;
    }
}