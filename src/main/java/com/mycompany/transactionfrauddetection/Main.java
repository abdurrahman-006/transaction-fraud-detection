package com.mycompany.transactionfrauddetection;

import com.mycompany.transactionfrauddetection.io.TransactionFileManager;
import com.mycompany.transactionfrauddetection.rules.HighAmountRule;
import com.mycompany.transactionfrauddetection.rules.LocationMismatchRule;
import com.mycompany.transactionfrauddetection.rules.VelocityRule;
import com.mycompany.transactionfrauddetection.service.FraudDetectionEngine;
import com.mycompany.transactionfrauddetection.ui.FraudDashboardView;
import java.util.List;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        TransactionFileManager fileManager = new TransactionFileManager();

        FraudDetectionEngine engine = new FraudDetectionEngine(List.of(
                new HighAmountRule(),
                new LocationMismatchRule(),
                new VelocityRule()
        ));

        FraudDashboardView dashboardView = new FraudDashboardView(fileManager, engine);

        Scene scene = new Scene(dashboardView.getView(), 950, 620);
        primaryStage.setTitle("Transaction Fraud Detection System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}