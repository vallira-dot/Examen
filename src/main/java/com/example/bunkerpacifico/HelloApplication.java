package com.example.bunkerpacifico;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/bunkerpacifico/ventana-principal.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Búnker Pacífico - Reservas");
        stage.setScene(scene);
        stage.show();
    }
}
