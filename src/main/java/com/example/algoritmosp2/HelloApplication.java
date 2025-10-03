package com.example.algoritmosp2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/algoritmosp2/IntefazMain.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setFullScreen(false);
        stage.setResizable(false);
        stage.setTitle("Practica 3 Costco");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> {
            System.exit(0);
        });
        stage.show();
    }


    public static void main(String[] args) {
        launch();
    }
}