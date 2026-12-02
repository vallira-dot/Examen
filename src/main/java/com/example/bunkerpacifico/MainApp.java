package com.example.bunkerpacifico;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApp extends Application {

    private static final String FXML_PATH = "/com/example/bunkerpacifico/ventana-principal.fxml";
    private static final String CSS_PATH = "/com/example/bunkerpacifico/view/estilo/estilo.css";

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = getClass().getResource(FXML_PATH);
        if (fxmlUrl == null) {
            throw new IOException("No se encontró el FXML en la ruta: " + FXML_PATH);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene escena = new Scene(root, 1024, 720);

        URL css = getClass().getResource(CSS_PATH);
        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Aviso: no se encontró el CSS en la ruta: " + CSS_PATH);
        }

        stage.setTitle("Búnker Pacífico | Gestión de Reservas");
        stage.setMinWidth(760);
        stage.setMinHeight(500);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}