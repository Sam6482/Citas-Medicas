package com.example.citasmedicas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        // --- ESTA LÍNEA ES IMPORTANTE PARA EL DISEÑO ---
        scene.getStylesheets().add(getClass().getResource("Styles.css").toExternalForm());
        // -----------------------------------------------

        stage.setTitle("Citas Médicas - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}