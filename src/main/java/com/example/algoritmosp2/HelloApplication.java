package com.example.algoritmosp2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        var url = HelloApplication.class.getResource("IntefazMain.fxml");
        if (url == null) {
            throw new IllegalStateException("No se encontró FXML en resources/com/example/algoritmosp2/interfazPandemia.fxml");
        }
        FXMLLoader fxmlLoader = new FXMLLoader(url);
        Scene scene = new Scene(fxmlLoader.load(), 545, 712);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}