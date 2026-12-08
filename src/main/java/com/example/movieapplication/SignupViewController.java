package com.example.movieapplication;

import java.io.IOException;
import java.util.regex.Pattern;

import com.example.movieapplication.Model.Customer;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

public class SignupViewController {

    @FXML
    private TextField emailTextField;

    @FXML
    private PasswordField passwordTextField;

    @FXML
    private TextField firstNameTextField;

    @FXML
    private TextField lastNameTextField;

    private void switchToLoginView(ActionEvent event) throws IOException {
        // 1. Load the new FXML view
        Parent newRoot = FXMLLoader.load(getClass().getResource("LoginView.fxml"));

        // 2. Get the current Scene from the event source and swap its root
        Scene currentScene = ((Node) event.getSource()).getScene();
        currentScene.setRoot(newRoot);
    }

    @FXML
    public void onBackButtonClick(ActionEvent event) throws IOException {
        switchToLoginView(event);

    }

    public void createAccount(String pEmail, String pPassword, String pFirstName, String pLastName) {
        Customer newCustomer = new Customer(pEmail, pFirstName, pLastName, pPassword);
        Customer.addCustomer(newCustomer);

    }

    @FXML
    public void onCreateAccountButtonClick(ActionEvent event) throws IOException {
        if (!checkForEmptyFields()) {
            return;
        } else if (!isValidEmail(emailTextField.getText())) {
            return;
        } else if (!isValidPassword(passwordTextField.getText())) {
            return;
        }
        createAccount(emailTextField.getText(), passwordTextField.getText(), firstNameTextField.getText(),
                lastNameTextField.getText());

        switchToLoginView(event);
    }

    @FXML
    private boolean isValidPassword(String pPassword) {
        Pattern PASSWORD_PATTERN = Pattern
                .compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
        if (PASSWORD_PATTERN.matcher(pPassword).matches()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Password");
            alert.setHeaderText(null);
            alert.setContentText(
                    "Password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            alert.showAndWait();
            return false;
        }
    }

    private boolean isValidEmail(String pEmailAddress) {
        Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        if (EMAIL_PATTERN.matcher(pEmailAddress).matches() && !Customer.isEmailAlreadyRegistered(pEmailAddress)) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Email");
            alert.setHeaderText(null);
            alert.setContentText("Please enter a valid email address.");
            alert.showAndWait();
            return false;
        }
    }

    private boolean checkForEmptyFields() {
        if (emailTextField.getText().isBlank() || passwordTextField.getText().isBlank()
                || firstNameTextField.getText().isBlank() || lastNameTextField.getText().isBlank()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Empty Fields");
            alert.setHeaderText(null);
            alert.setContentText("Please fill in all fields.");
            alert.showAndWait();
            return false;
        }
        return true;
    }
}
