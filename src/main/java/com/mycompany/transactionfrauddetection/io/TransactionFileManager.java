package com.mycompany.transactionfrauddetection.io;

import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.FraudAlert;
import com.mycompany.transactionfrauddetection.model.Transaction;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class TransactionFileManager {

    public List<Account> loadAccounts(Path filePath) throws IOException, InvalidTransactionException {
        List<Account> accounts = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String cleaned = line.replace("\uFEFF", "").trim();
                if (cleaned.startsWith("\"") && cleaned.endsWith("\"") && cleaned.length() >= 2) {
                    cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
                }
                if (cleaned.isEmpty() || cleaned.startsWith("#")) {
                    continue;
                }

                String[] parts = cleaned.split(",");
                if (parts.length < 4) {
                    throw new InvalidTransactionException(
                            "Invalid account row at line " + lineNumber + ": expected 4 columns.");
                }

                String accountId = parts[0].replace("\"", "").trim();
                String holderName = parts[1].replace("\"", "").trim();
                String homeLocation = parts[2].replace("\"", "").trim();
                String dailyLimitStr = parts[3].replace("\"", "").trim();

                if (lineNumber == 1 && (accountId.equalsIgnoreCase("accountId")
                        || dailyLimitStr.equalsIgnoreCase("dailyLimit"))) {
                    continue;
                }

                if (accountId.isEmpty() || holderName.isEmpty()) {
                    throw new InvalidTransactionException(
                            "Missing accountId or holderName at line " + lineNumber + ".");
                }

                double dailyLimit;
                try {
                    dailyLimit = Double.parseDouble(dailyLimitStr);
                } catch (NumberFormatException ex) {
                    throw new InvalidTransactionException(
                            "Invalid dailyLimit at line " + lineNumber + ": " + dailyLimitStr, ex);
                }

                if (dailyLimit < 0) {
                    throw new InvalidTransactionException(
                            "Negative dailyLimit at line " + lineNumber + ": " + dailyLimit);
                }

                accounts.add(new Account(accountId, holderName, homeLocation, dailyLimit));
            }
        }
        return accounts;
    }

    public List<Transaction> loadTransactions(Path filePath) throws IOException, InvalidTransactionException {
        List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String cleaned = line.replace("\uFEFF", "").trim();
                if (cleaned.startsWith("\"") && cleaned.endsWith("\"") && cleaned.length() >= 2) {
                    cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
                }
                if (cleaned.isEmpty() || cleaned.startsWith("#")) {
                    continue;
                }

                String[] parts = cleaned.split(",");
                if (parts.length < 6) {
                    throw new InvalidTransactionException(
                            "Invalid transaction row at line " + lineNumber + ": expected 6 columns.");
                }

                String txId = parts[0].replace("\"", "").trim();
                String accId = parts[1].replace("\"", "").trim();
                String amountStr = parts[2].replace("\"", "").trim();
                String location = parts[3].replace("\"", "").trim();
                String timestampStr = parts[4].replace("\"", "").trim();
                String category = parts[5].replace("\"", "").trim();

                if (lineNumber == 1 && (txId.equalsIgnoreCase("transactionId")
                        || amountStr.equalsIgnoreCase("amount"))) {
                    continue;
                }

                if (txId.isEmpty() || accId.isEmpty()) {
                    throw new InvalidTransactionException(
                            "Missing transactionId or accountId at line " + lineNumber + ".");
                }

                double amount;
                try {
                    amount = Double.parseDouble(amountStr);
                } catch (NumberFormatException ex) {
                    throw new InvalidTransactionException(
                            "Invalid amount at line " + lineNumber + ": " + amountStr, ex);
                }

                if (amount < 0) {
                    throw new InvalidTransactionException(
                            "Negative transaction amount at line " + lineNumber + ": " + amount);
                }

                LocalDateTime timestamp;
                try {
                    timestamp = LocalDateTime.parse(timestampStr);
                } catch (DateTimeParseException ex) {
                    throw new InvalidTransactionException(
                            "Invalid timestamp at line " + lineNumber + ": " + timestampStr, ex);
                }

                transactions.add(new Transaction(txId, accId, amount, location, timestamp, category));
            }
        }
        return transactions;
    }

    public void writeAlertsToFile(Path filePath, List<FraudAlert> alerts) throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("transactionId,riskScore,severity,reason");
            writer.newLine();
            if (alerts != null) {
                for (FraudAlert alert : alerts) {
                    String safeReason = alert.getReason().replace(",", ";");
                    writer.write(alert.getTransactionId() + ","
                            + alert.getRiskScore() + ","
                            + alert.getSeverity() + ","
                            + safeReason);
                    writer.newLine();
                }
            }
        }
    }

    public void appendAuditLog(Path filePath, String message) throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(LocalDateTime.now() + " - " + message);
            writer.newLine();
        }
    }
}