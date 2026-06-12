package com.locationvoitures.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.io.IOException;

public class SceneRouter {
    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void navigate(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                SceneRouter.class.getResource("/fxml/" + fxmlFile));
            Parent root = loader.load();

            // Adapter le root à la taille de la fenêtre
            if (root instanceof javafx.scene.layout.Region region) {
                region.setPrefWidth(primaryStage.getWidth());
                region.setPrefHeight(primaryStage.getHeight());

                primaryStage.widthProperty().addListener((obs, o, n) ->
                    region.setPrefWidth(n.doubleValue()));
                primaryStage.heightProperty().addListener((obs, o, n) ->
                    region.setPrefHeight(n.doubleValue()));
            }

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            System.err.println("Cannot load screen: " + fxmlFile);
            e.printStackTrace();
        }
    }
}