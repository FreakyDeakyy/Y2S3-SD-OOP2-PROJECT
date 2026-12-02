package com.example.movieapplication;

import java.io.IOException;

import com.example.movieapplication.Model.TestingHelper;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MovieApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("MainPageView.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(MovieApplication.class.getResource("css/application.css").toExternalForm());
        stage.setTitle("Main Page");
        stage.setScene(scene);
        stage.show();
        TestingHelper.testAll();
    }
}
