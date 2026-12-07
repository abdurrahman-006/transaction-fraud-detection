package com.mycompany.transactionfrauddetection.ui;

import com.mycompany.transactionfrauddetection.io.InvalidTransactionException;
import com.mycompany.transactionfrauddetection.io.TransactionFileManager;
import com.mycompany.transactionfrauddetection.model.Account;
import com.mycompany.transactionfrauddetection.model.FraudAlert;
import com.mycompany.transactionfrauddetection.model.FraudAlert.Severity;
import com.mycompany.transactionfrauddetection.model.Transaction;
import com.mycompany.transactionfrauddetection.service.FraudDetectionEngine;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class FraudDashboardView {

    private final TransactionFileManager fileManager;
    private final FraudDetectionEngine engine;

    private final ObservableList<FraudAlert> allAlerts = FXCollections.observableArrayList();
    private final ObservableList<FraudAlert> filteredAlerts = FXCollections.observableArrayList();

    private final TextField searchField = new TextField();
    private final Button loadAccountsButton = new Button("Load Accounts CSV");
    private final Button loadTransactionsButton = new Button("Load & Scan Transactions");
    private final Button exportAlertsButton = new Button("Export Alerts");
    private final Button clearSearchButton = new Button("Clear");
    private final Label statusLabel = new Label("Accounts loaded: 0 | Alerts: 0");
    private final TableView<FraudAlert> alertTable = new TableView<>();

    private List<Account> loadedAccounts = new ArrayList<>();

    public FraudDashboardView(TransactionFileManager fileManager, FraudDetectionEngine engine) {
        this.fileManager = fileManager;
        this.engine = engine;
        setupTableColumns();
        setupEvents();
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        Label titleLabel = new Label("Transaction Fraud Detection Dashboard");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        searchField.setPromptText("Search by Transaction ID, Severity, or Reason...");
        searchField.setPrefWidth(250);

        HBox actionBar = new HBox(10, loadAccountsButton, loadTransactionsButton, exportAlertsButton);
        HBox searchBar = new HBox(10, searchField, clearSearchButton);
        VBox topContainer = new VBox(8, titleLabel, actionBar, searchBar);
        topContainer.setPadding(new Insets(0, 0, 12, 0));

        alertTable.setItems(filteredAlerts);
        alertTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        HBox bottomBar = new HBox(statusLabel);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));

        root.setTop(topContainer);
        root.setCenter(alertTable);
        root.setBottom(bottomBar);

        return root;
    }

    private void setupTableColumns() {
        TableColumn<FraudAlert, String> txIdCol = new TableColumn<>("Transaction ID");
        txIdCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTransactionId()));

        TableColumn<FraudAlert, Number> scoreCol = new TableColumn<>("Risk Score");
        scoreCol.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getRiskScore()));

        TableColumn<FraudAlert, Severity> severityCol = new TableColumn<>("Severity");
        severityCol.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getSeverity()));

        TableColumn<FraudAlert, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getReason()));

        alertTable.getColumns().setAll(List.of(txIdCol, scoreCol, severityCol, reasonCol));
    }

    private void setupEvents() {
        loadAccountsButton.setOnAction(event -> handleLoadAccounts());
        loadTransactionsButton.setOnAction(event -> handleLoadAndScanTransactions());
        exportAlertsButton.setOnAction(event -> handleExportAlerts());
        clearSearchButton.setOnAction(event -> {
            searchField.clear();
            applyFilter("");
        });
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter(newVal));
    }

    private void handleLoadAccounts() {
        File selected = chooseCsvFile("Select Accounts CSV");
        if (selected == null) {
            return;
        }
        try {
            loadedAccounts = fileManager.loadAccounts(selected.toPath());
            fileManager.appendAuditLog(Path.of("logs/audit.log"),
                    "Loaded " + loadedAccounts.size() + " accounts from " + selected.getName());
            updateStatus();
            showAlert(Alert.AlertType.INFORMATION, "Accounts Loaded",
                    "Successfully loaded " + loadedAccounts.size() + " accounts.");
        } catch (IOException | InvalidTransactionException ex) {
            showAlert(Alert.AlertType.ERROR, "Account Load Error", ex.getMessage());
        }
    }

    private void handleLoadAndScanTransactions() {
        File selected = chooseCsvFile("Select Transactions CSV");
        if (selected == null) {
            return;
        }
        try {
            List<Transaction> transactions = fileManager.loadTransactions(selected.toPath());
            List<FraudAlert> generatedAlerts = engine.evaluateAll(transactions, loadedAccounts);

            for (Transaction tx : transactions) {
                Account matched = findAccountById(tx.getAccountId());
                if (matched != null) {
                    matched.addRecentTransaction(tx);
                }
            }

            allAlerts.setAll(generatedAlerts);
            applyFilter(searchField.getText());
            fileManager.appendAuditLog(Path.of("logs/audit.log"),
                    "Scanned " + transactions.size() + " transactions from "
                            + selected.getName() + " -> " + generatedAlerts.size() + " alerts.");
            updateStatus();
        } catch (IOException | InvalidTransactionException ex) {
            showAlert(Alert.AlertType.ERROR, "Transaction Scan Error", ex.getMessage());
        }
    }

    private void handleExportAlerts() {
        if (allAlerts.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Alerts", "There are no fraud alerts to export.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Fraud Alerts CSV");
        chooser.setInitialFileName("fraud_alerts.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File target = chooser.showSaveDialog(alertTable.getScene().getWindow());
        if (target == null) {
            return;
        }
        try {
            fileManager.writeAlertsToFile(target.toPath(), new ArrayList<>(allAlerts));
            fileManager.appendAuditLog(Path.of("logs/audit.log"),
                    "Exported " + allAlerts.size() + " alerts to " + target.getName());
            showAlert(Alert.AlertType.INFORMATION, "Export Complete",
                    "Alerts saved to " + target.getAbsolutePath());
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "Export Error", ex.getMessage());
        }
    }

    private void applyFilter(String query) {
        String trimmed = (query == null) ? "" : query.trim().toLowerCase();
        if (trimmed.isEmpty()) {
            filteredAlerts.setAll(allAlerts);
            return;
        }
        List<FraudAlert> matches = new ArrayList<>();
        for (FraudAlert alert : allAlerts) {
            boolean idMatch = alert.getTransactionId() != null
                    && alert.getTransactionId().toLowerCase().contains(trimmed);
            boolean severityMatch = alert.getSeverity() != null
                    && alert.getSeverity().name().toLowerCase().contains(trimmed);
            boolean reasonMatch = alert.getReason() != null
                    && alert.getReason().toLowerCase().contains(trimmed);
            if (idMatch || severityMatch || reasonMatch) {
                matches.add(alert);
            }
        }
        filteredAlerts.setAll(matches);
    }

    private Account findAccountById(String accountId) {
        if (accountId == null) {
            return null;
        }
        for (Account acc : loadedAccounts) {
            if (accountId.equals(acc.getAccountId())) {
                return acc;
            }
        }
        return null;
    }

    private File chooseCsvFile(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV / TXT Files", "*.csv", "*.txt"));
        return chooser.showOpenDialog(alertTable.getScene().getWindow());
    }

    private void updateStatus() {
        statusLabel.setText("Accounts loaded: " + loadedAccounts.size()
                + " | Total alerts: " + allAlerts.size()
                + " | Showing: " + filteredAlerts.size());
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}