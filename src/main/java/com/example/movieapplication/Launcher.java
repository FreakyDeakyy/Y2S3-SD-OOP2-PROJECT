package com.example.movieapplication;

import javafx.application.Application;

/**
 * Wrapper entry point for starting the JavaFX movie application.
 * Delegates execution to {@link MovieApplication} to avoid JavaFX module-path
 * loading issues when running from a shaded JAR or IDE.
 *
 * @author Nathan Cliche
 */
public class Launcher {

    /**
     * Launches the JavaFX runtime with {@link MovieApplication}.
     *
     * @param args Command-line arguments passed to the application.
     */
    public static void main(String[] args) {
        Application.launch(MovieApplication.class, args);
    }
}
