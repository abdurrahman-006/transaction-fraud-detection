# Transaction Fraud Detection

A JavaFX desktop application for monitoring financial transactions, evaluating configurable fraud detection rules, generating risk alerts, and inspecting results through an interactive dashboard.

## Overview

Financial and payment platforms need reliable ways to flag suspicious transfers before or after settlement. This application loads customer account profiles and transaction records, evaluates each transaction using polymorphic fraud rules, computes a composite risk score, assigns a severity level, exports alerts, and records operational activity in an audit log.

## Key Features

- **Domain Modeling:** Represents `Transaction`, `Account` (with transaction history), and `FraudAlert` using strongly typed fields and a `Severity` enum (`LOW`, `MEDIUM`, `HIGH`).
- **Polymorphic Rule Engine:** Extensible `FraudRule` hierarchy supporting `HighAmountRule`, `LocationMismatchRule`, and `VelocityRule`.
- **Risk Scoring & Severity Classification:** Aggregates scores from triggered rules, combines human-readable reasons, and classifies alerts (`HIGH` for `>= 70.0`, `MEDIUM` for `>= 40.0`, and `LOW` otherwise).
- **CSV/TXT Ingestion & Audit Logging:** Reads account and transaction data, exports flagged alerts to `fraud_alerts.csv`, and appends chronological entries to `logs/audit.log` using `try-with-resources`.
- **Interactive JavaFX Dashboard:** Provides file loading, transaction scanning, real-time search/filtering, filter reset, alert export, `TableView` display, and `Alert` dialogs.

## Project & Package Structure

```text
transaction-fraud-detection/
├── pom.xml
├── nbactions.xml
├── accounts.csv
├── transactions.csv
├── fraud_alerts.csv
└── src/main/java/
    ├── Main.java
    ├── model/        # Transaction, Account, FraudAlert
    ├── rules/        # FraudRule, HighAmountRule, LocationMismatchRule, VelocityRule
    ├── service/      # FraudDetectionEngine
    ├── io/           # TransactionFileManager, InvalidTransactionException
    └── ui/           # FraudDashboardView
```

## UML Diagram
- [UML (PDF)](uml.pdf)
