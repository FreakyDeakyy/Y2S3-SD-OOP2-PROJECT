package com.example.movieapplication;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX {@link Application} entry point for the movie application.
 * Loads the primary layout ({@code MainPageView.fxml}), applies the application
 * stylesheet, and displays the main window.
 *
 * @author Nathan Cliche
 */
public class MovieApplication extends Application {

    /**
     * Initializes and displays the primary application {@link Stage} with the
     * main page view and CSS styling.
     *
     * @param stage The primary {@link Stage} provided by the JavaFX runtime.
     * @throws IOException If {@code MainPageView.fxml} cannot be loaded.
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("MainPageView.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(MovieApplication.class.getResource("css/application.css").toExternalForm());
        stage.setTitle("Main Page");
        stage.setScene(scene);
        stage.show();
    }
}
