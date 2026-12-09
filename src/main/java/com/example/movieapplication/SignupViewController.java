package com.example.movieapplication;

import java.io.IOException;
import java.util.regex.Pattern;

import com.example.movieapplication.Model.Customer;
import com.example.movieapplication.Model.CustomerRepository;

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

/**
 * Controller for the Sign-Up view in the movie application. Handles input
 * validation, new {@link Customer} account registration, and navigation back to
 * the login screen.
 *
 * @author Owen Huxter
 */
public class SignupViewController {

    private CustomerRepository customerRepository = new CustomerRepository();
    private MainPageViewController mainPageController;

    /** Text field for entering the new user's email address. */
    @FXML
    private TextField emailTextField;

    /** Password field for entering the new user's password. */
    @FXML
    private PasswordField passwordTextField;

    /** Text field for entering the new user's first name. */
    @FXML
    private TextField firstNameTextField;

    /** Text field for entering the new user's last name. */
    @FXML
    private TextField lastNameTextField;

    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public void setMainPageController(MainPageViewController mainPageController) {
        this.mainPageController = mainPageController;
    }

    /**
     * Loads {@code LoginView.fxml} and replaces the root of the current
     * {@link Scene} to return the user to the login screen.
     *
     * @param event The {@link ActionEvent} used to retrieve the active scene.
     * @throws IOException If {@code LoginView.fxml} cannot be loaded.
     */
    private void switchToLoginView(ActionEvent event) throws IOException {
        // 1. Load the new FXML view
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
        Parent newRoot = fxmlLoader.load();
        LoginViewController loginViewController = fxmlLoader.getController();
        loginViewController.setCustomerRepository(customerRepository);
        loginViewController.setMainPageController(mainPageController);

        // 2. Get the current Scene from the event source and swap its root
        Scene currentScene = ((Node) event.getSource()).getScene();
        currentScene.setRoot(newRoot);
    }

    /**
     * Navigates back to the login screen without creating a new account.
     *
     * @param event The event triggered by clicking the Back button.
     * @throws IOException If {@code LoginView.fxml} cannot be loaded.
     */
    @FXML
    public void onBackButtonClick(ActionEvent event) throws IOException {
        switchToLoginView(event);
    }

    /**
     * Instantiates a new {@link Customer} and registers them in the
     * application's customer list.
     *
     * @param pEmail The customer's email address.
     * @param pPassword The customer's chosen password.
     * @param pFirstName The customer's first name.
     * @param pLastName The customer's last name.
     */
    public void createAccount(String pEmail, String pPassword, String pFirstName, String pLastName) {
        Customer newCustomer = new Customer(pEmail, pFirstName, pLastName, pPassword);
        customerRepository.addCustomer(newCustomer);
    }

    /**
     * Validates all form inputs (non-empty fields, valid/unique email, and
     * strong password), creates the customer account if valid, and redirects to
     * the login view.
     *
     * @param event The event triggered by clicking the Create Account button.
     * @throws IOException If {@code LoginView.fxml} cannot be loaded after
     * registration.
     */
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
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Account Created");
        alert.setHeaderText(null);
        alert.setContentText("Your account has been successfully created. You can now log in.");
        alert.showAndWait();
        switchToLoginView(event);
    }

    /**
     * Validates that the provided password is at least 8 characters long and
     * contains at least one uppercase letter, one lowercase letter, one digit,
     * and one special character. Displays an error alert if the password fails
     * validation.
     *
     * @param pPassword The password string to validate.
     * @return {@code true} if the password meets complexity requirements;
     * {@code false} otherwise.
     */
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

    /**
     * Validates that the provided email address matches standard email
     * formatting and is not already registered in {@link Customer}. Displays an
     * error alert if the email is invalid or already in use.
     *
     * @param pEmailAddress The email address to validate.
     * @return {@code true} if the email is properly formatted and unregistered;
     * {@code false} otherwise.
     */
    private boolean isValidEmail(String pEmailAddress) {
        Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        if (EMAIL_PATTERN.matcher(pEmailAddress).matches()
                && !customerRepository.isEmailAlreadyRegistered(pEmailAddress)) {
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

    /**
     * Checks whether any of the registration input fields are blank. Displays
     * an error alert if one or more fields are empty.
     *
     * @return {@code true} if all fields contain non-whitespace text;
     * {@code false} otherwise.
     */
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
