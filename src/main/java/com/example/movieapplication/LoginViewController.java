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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginViewController {

    @FXML
    private TextField emailTextField;
    @FXML
    private PasswordField passwordTextField;

    private final Manager testManager = new Manager("manager@movie.com", "Jane", "Doe", "admin123", 1);
    private final Customer testCustomer = new Customer("customer@movie.com", "John", "Doe", "user123");

    // Reference to the "normal main page" stage
    private Stage mainStage;

    // Call this method from your normal main page controller when opening the
    // Login window
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    @FXML
    public void onSignInButtonClick() throws IOException {
        String emailString = emailTextField.getText().trim().toLowerCase();
        String passwordString = passwordTextField.getText().trim();

        if (emailString.isEmpty() || passwordString.isEmpty()) {
            showErrorAlert("Empty Fields", "Please enter both email and password.");
            return;
        }

        // Check Manager
        if (emailString.equalsIgnoreCase(testManager.getEmail()) && passwordString.equals(testManager.getPassword())) {
            switchMainStage(true, false); // Manager = true, Customer = false
            return;
        }

        // Check hardcoded testCustomer OR any newly registered Customer
        Customer loggedInCustomer = findMatchingCustomer(emailString, passwordString);

        if (loggedInCustomer != null) {
            switchMainStage(false, true);
        } else {
            showErrorAlert("Invalid Credentials", "Please enter valid credentials.");
        }
    }

    private Customer findMatchingCustomer(String email, String password) {
        // Check default test customer
        if (email.equalsIgnoreCase(testCustomer.getEmail()) && password.equals(testCustomer.getPassword())) {
            return testCustomer;
        }

        // Check all customers added via SignupViewController
        for (Customer customer : Customer.getCustomerList()) {
            if (customer.getEmail().equalsIgnoreCase(email) && customer.getPassword().equals(password)) {
                return customer;
            }
        }

        return null;
    }

    // Update switchMainStage to accept the booleans and pass them to
    // MainPageViewController:
    private void switchMainStage(boolean isManager, boolean isCustomer) throws IOException {
        // TODO: Switch back to main page with the original view window, not a
        // new one.
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("MainPageView.fxml"));
        Parent root = fxmlLoader.load();

        // Tell the new MainPageViewController who logged in!
        MainPageViewController mainController = fxmlLoader.getController();
        mainController.setCustomerType(isManager, isCustomer);

        Stage loginStage = (Stage) emailTextField.getScene().getWindow();

        if (mainStage != null) {
            mainStage.setScene(new Scene(root));
            mainStage.show();
            loginStage.close();
        } else {
            loginStage.setScene(new Scene(root));
            loginStage.show();
        }
    }

    @FXML
    public void onSignUpButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("SignUpView.fxml"));
        Parent root = fxmlLoader.load();
        Stage stage = (Stage) emailTextField.getScene().getWindow();
        stage.setTitle("Sign Up");
        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    public void onBackButtonClick(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
