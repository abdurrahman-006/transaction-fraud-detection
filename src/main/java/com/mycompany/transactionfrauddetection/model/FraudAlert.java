package com.mycompany.transactionfrauddetection.model;

public class FraudAlert {

    public enum Severity {
        LOW,
        MEDIUM,
        HIGH
    }

    private final String transactionId;
    private final double riskScore;
    private final String reason;
    private final Severity severity;

    public FraudAlert(String transactionId, double riskScore, String reason, Severity severity) {
        this.transactionId = transactionId;
        this.riskScore = riskScore;
        this.reason = reason;
        this.severity = severity;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public double getRiskScore() {
        return riskScore;
    }

    public String getReason() {
        return reason;
    }

    public Severity getSeverity() {
        return severity;
    }

    @Override
    public String toString() {
        return "FraudAlert{" +
                "transactionId='" + transactionId + '\'' +
                ", riskScore=" + riskScore +
                ", severity=" + severity +
                ", reason='" + reason + '\'' +
                '}';
    }
}