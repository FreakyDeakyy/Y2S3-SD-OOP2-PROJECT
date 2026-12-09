package com.example.movieapplication;

import java.io.IOException;

import com.example.movieapplication.Model.Customer;
import com.example.movieapplication.Model.CustomerRepository;
import com.example.movieapplication.Model.Manager;
import com.example.movieapplication.Model.MovieRepository;
import com.example.movieapplication.Model.ScreeningRepository;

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

/**
 * Controller for the Login view in the movie application. Handles user
 * authentication for both managers and customers, navigation to the sign-up
 * screen, and transitioning back to the main catalog view with the
 * authenticated user's role.
 *
 * @author Nathan Cliche
 */
public class LoginViewController {

    /** Text field for entering the user's email address. */
    @FXML
    private TextField emailTextField;

    /** Password field for entering the user's password. */
    @FXML
    private PasswordField passwordTextField;

    /**
     * Hardcoded test {@link Manager} account for demonstration and
     * authentication.
     */
    private final Manager testManager = new Manager("manager@movie.com", "Jane", "Doe", "admin123", 1);

    /**
     * Hardcoded test {@link Customer} account for demonstration and
     * authentication.
     */
    private final Customer testCustomer = new Customer("customer@movie.com", "John", "Doe", "user123");

    /**
     * Reference to the primary application {@link Stage} hosting the main page
     * view.
     */
    private Stage mainStage;

    /** Main page that owns the repositories used before login. */
    private MainPageViewController mainPageController;
    private CustomerRepository customerRepository = new CustomerRepository();

    /**
     * Sets the reference to the primary application {@link Stage} so it can be
     * updated upon successful login. Should be called by the main page
     * controller when opening the login window.
     *
     * @param mainStage The main application {@link Stage}.
     */
    public void setMainStage(Stage mainStage) {
        this.mainStage = mainStage;
    }

    public void setMainPageController(MainPageViewController mainPageController) {
        this.mainPageController = mainPageController;
        if (mainPageController != null) {
            customerRepository = mainPageController.getCustomerRepository();
        }
    }

    public void setCustomerRepository(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Validates the entered credentials and authenticates the user as either a
     * manager or a customer. Displays an error alert if fields are empty or
     * credentials do not match.
     *
     * @throws IOException If {@code MainPageView.fxml} cannot be loaded upon
     * successful login.
     */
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

    /**
     * Searches for a {@link Customer} matching the provided email and password,
     * checking both the default test customer and all customers registered via
     * the sign-up view.
     *
     * @param email The email address to match (case-insensitive).
     * @param password The exact password to match.
     * @return The matching {@link Customer} instance, or {@code null} if no
     * match is found.
     */
    private Customer findMatchingCustomer(String email, String password) {
        // Check default test customer
        if (email.equalsIgnoreCase(testCustomer.getEmail()) && password.equals(testCustomer.getPassword())) {
            return testCustomer;
        }

        // Check all customers added via SignupViewController
        for (Customer customer : customerRepository.getCustomerList()) {
            if (customer.getEmail().equalsIgnoreCase(email) && customer.getPassword().equals(password)) {
                return customer;
            }
        }

        return null;
    }

    /**
     * Loads {@code MainPageView.fxml}, passes the authenticated user's role
     * flags to {@link MainPageViewController}, updates the main application
     * stage, and closes the login window.
     *
     * @param isManager {@code true} if the authenticated user is a manager.
     * @param isCustomer {@code true} if the authenticated user is a customer.
     * @throws IOException If {@code MainPageView.fxml} cannot be loaded.
     */
    private void switchMainStage(boolean isManager, boolean isCustomer) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("MainPageView.fxml"));
        Parent root = fxmlLoader.load();

        // Transfer application state before setting the authenticated role.
        MainPageViewController mainController = fxmlLoader.getController();
        if (mainPageController != null) {
            MovieRepository movieRepository = mainPageController.getMovieRepository();
            ScreeningRepository screeningRepository = mainPageController.getScreeningRepository();
            mainController.setRepositories(movieRepository, screeningRepository, customerRepository);
        }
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

    /**
     * Navigates from the login view to the user registration screen
     * ({@code SignUpView.fxml}) within the current stage.
     *
     * @throws IOException If {@code SignUpView.fxml} cannot be loaded.
     */
    @FXML
    public void onSignUpButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("SignUpView.fxml"));
        Parent root = fxmlLoader.load();
        SignupViewController signupViewController = fxmlLoader.getController();
        signupViewController.setCustomerRepository(customerRepository);
        signupViewController.setMainPageController(mainPageController);
        Stage stage = (Stage) emailTextField.getScene().getWindow();
        stage.setTitle("Sign Up");
        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * Closes the login window without authenticating and returns to the
     * previous view.
     *
     * @param actionEvent The event triggered by clicking the Back button.
     */
    @FXML
    public void onBackButtonClick(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    /**
     * Displays a blocking error dialog with the specified title and message.
     *
     * @param title The title text shown in the alert window header bar.
     * @param content The descriptive error message displayed inside the alert
     * body.
     */
    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
