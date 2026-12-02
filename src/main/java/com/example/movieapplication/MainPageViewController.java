package com.example.movieapplication;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class MainPageViewController {

    @FXML
    private Button loginSignupButton;

    @FXML
    public void initialize() {

    }

    @FXML
    private void onRightMovieArrowButtonClick(ActionEvent event) {

    }

    @FXML
    private void onLeftMovieArrowButtonClick(ActionEvent event) {

    }

    @FXML
    public void loginSignupButtonClick() {
        System.out.println("Login/Signup button clicked!");
        openLoginWindow();
    }

    @FXML
    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();

            LoginViewController loginViewController = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Login!");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
