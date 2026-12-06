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

    private final Manager testManager = new Manager("manager@movie.com", "Jane", "Doe", "admin123", 1);
    private final Customer testCustomer = new Customer("customer@movie.com", "John", "Doe", "user123");

    // Reference to the "normal main page" stage
    private Stage mainStage;

    // Call this method from your normal main page controller when opening the Login window
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    @FXML
    public void onSignInButtonClick() throws IOException {
        String emailString = emailTextField.getText();
        String passwordString = passwordTextField.getText();

        if (emailString.equals(testManager.getEmail()) && passwordString.equals(testManager.getPassword())) {
            switchMainStage("MainPageViewManager.fxml");
        } else if (emailString.equals(testCustomer.getEmail()) && passwordString.equals(testCustomer.getPassword())) {
            switchMainStage("MainPageViewCustomer.fxml");
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Credentials");
            alert.setHeaderText(null);
            alert.setContentText("Please enter valid credentials.");
            alert.showAndWait();
        }
    }

    private void switchMainStage(String fxmlFile) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource(fxmlFile));
        Parent root = fxmlLoader.load();

        // Get the current login window stage
        Stage loginStage = (Stage) emailTextField.getScene().getWindow();

        if (mainStage != null) {
            // Replace the normal main page's content with the new Manager/Customer view
            mainStage.setScene(new Scene(root));
            mainStage.show();
            // Close the login popup window
            loginStage.close();
        } else {
            // Fallback: If login wasn't a popup, just replace the current window's scene
            loginStage.setScene(new Scene(root));
            loginStage.show();
        }
    }

    @FXML
    public void onSignUpButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("SignUpView.fxml"));
        Parent root = fxmlLoader.load();
        Stage stage = (Stage) emailTextField.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    public void onBackButtonClick(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}
