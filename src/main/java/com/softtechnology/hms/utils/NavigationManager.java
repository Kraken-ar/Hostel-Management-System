package com.softtechnology.hms.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class NavigationManager {

    private static NavigationManager instance;
    private Stage primaryStage;

    private NavigationManager() {}

    public static NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void navigateToLogin() {
        loadScene("/fxml/login.fxml", "/css/login.css", 500, 620, false);
    }

    public void navigateToMain() {
        loadScene("/fxml/main.fxml", "/css/main.css", 1400, 860, true);
    }

    private void loadScene(String fxmlPath, String cssPath, double width, double height, boolean maximizable) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) throw new RuntimeException("Cannot find FXML: " + fxmlPath);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);

            URL cssUrl = getClass().getResource(cssPath);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setScene(scene);
            primaryStage.setResizable(maximizable);

            if (maximizable) {
                primaryStage.setMinWidth(1200);
                primaryStage.setMinHeight(700);
            } else {
                primaryStage.setMinWidth(500);
                primaryStage.setMinHeight(600);
            }

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Failed to load screen: " + e.getMessage());
        }
    }

    public <T> T loadFXML(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) throw new RuntimeException("Cannot find FXML: " + fxmlPath);
            FXMLLoader loader = new FXMLLoader(url);
            loader.load();
            return loader.getController();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public FXMLLoader getFXMLLoader(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) throw new RuntimeException("Cannot find FXML: " + fxmlPath);
            return new FXMLLoader(url);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
