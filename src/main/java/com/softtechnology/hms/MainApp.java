package com.softtechnology.hms;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.database.DatabaseInitializer;
import com.softtechnology.hms.utils.NavigationManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            DatabaseManager.getInstance().initialize();
            DatabaseInitializer.initialize();

            NavigationManager.getInstance().setPrimaryStage(primaryStage);

            primaryStage.setTitle("SoftTechnology Hotel Management System");
            primaryStage.setMinWidth(1280);
            primaryStage.setMinHeight(780);
            primaryStage.setWidth(1400);
            primaryStage.setHeight(860);

            primaryStage.setOnCloseRequest(event -> {
                DatabaseManager.getInstance().close();
                Platform.exit();
            });

            NavigationManager.getInstance().navigateToLogin();
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        DatabaseManager.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
