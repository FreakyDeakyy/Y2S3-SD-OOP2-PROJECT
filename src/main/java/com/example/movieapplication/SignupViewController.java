package com.example.movieapplication;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class SignupViewController {

    private void switchToLoginView(ActionEvent event) throws IOException {
        // 1. Load the new FXML view
        Parent newRoot = FXMLLoader.load(getClass().getResource("LoginView.fxml"));

        // 2. Get the current Scene from the event source and swap its root
        Scene currentScene = ((Node) event.getSource()).getScene();
        currentScene.setRoot(newRoot);
    }

    @FXML
    private void onBackButtonClick(ActionEvent event) throws IOException {
        switchToLoginView(event);

    }

    @FXML
    private void onCreateAccountButtonClick(ActionEvent event) throws IOException {
        switchToLoginView(event);
    }
}
