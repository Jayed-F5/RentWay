package com.locationvoitures;

import com.locationvoitures.util.SceneRouter;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {

    @Override
public void start(Stage primaryStage) {
    primaryStage.initStyle(StageStyle.TRANSPARENT);
    SceneRouter.setPrimaryStage(primaryStage);
    primaryStage.setTitle("Location de Voitures");
    primaryStage.setResizable(true);

    // D'abord naviguer
    SceneRouter.navigate("auth/login.fxml");

    // Ensuite maximiser après que la scène est chargée
    primaryStage.setMaximized(true);
    primaryStage.show();
}

    public static void main(String[] args) {
        launch(args);
    }
}