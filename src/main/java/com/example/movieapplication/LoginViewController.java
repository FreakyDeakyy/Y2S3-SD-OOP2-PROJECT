package com.example.movieapplication;

import java.io.IOException;

import com.example.movieapplication.Model.Customer;
import com.example.movieapplication.Model.Manager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginViewController {
    @FXML
    private TextField emailTextField;

    @FXML
    private TextField passwordTextField;

    private Manager testManager;

    private Customer testCustomer;

    @FXML
    public void onSignInButtonClick(ActionEvent actionEvent) throws IOException {
        String emailString = emailTextField.getText();
        String passwordString = passwordTextField.getText();
        if (emailString.equals(testManager.getEmail()) && passwordString.equals(testManager.getPassword())) {
            FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("MainPageViewManager.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) emailTextField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Credentials");
            alert.setHeaderText(null);
            alert.setContentText("Please enter valid credentials.");
            alert.showAndWait();
        }

        if (emailString.equals(testCustomer.getEmail()) && passwordString.equals(testCustomer.getPassword())) {
            FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("MainPageViewCustomer.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) emailTextField.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Credentials");
            alert.setHeaderText(null);
            alert.setContentText("Please enter valid credentials.");
            alert.showAndWait();
        }
    }

    public void onSignUpButtonClick(ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("SignUpView.fxml"));
        Parent root = fxmlLoader.load();
        Stage stage = (Stage) emailTextField.getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    public void onBackButtonClick(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}
