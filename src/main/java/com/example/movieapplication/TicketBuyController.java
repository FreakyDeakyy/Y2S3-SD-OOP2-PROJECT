package com.example.movieapplication;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.Screening;
import com.example.movieapplication.Model.ScreeningRepository;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/**
 * Controller for the Buy Ticket modal view in the movie application. Displays
 * movie details, filters available {@link Screening} times by date, calculates
 * ticket totals dynamically, and enforces customer login before purchase.
 *
 * @author Owen Huxter
 */
public class TicketBuyController {

    /** Image view displaying the poster of the selected movie. */
    @FXML
    private ImageView moviePosterImageView;

    /** Text field displaying the title of the selected movie. */
    @FXML
    private TextField movieTitleTextField;

    /**
     * List view displaying available {@link Screening} slots for the chosen
     * date.
     */
    @FXML
    private ListView<Screening> movieScreeningListView;

    /**
     * Date picker used to filter screenings by a specific {@link LocalDate}.
     */
    @FXML
    private DatePicker movieScreeingDatePicker;

    /** Label displaying the currently selected number of tickets. */
    @FXML
    private Label totalTicketsLabel;

    /** Button used to decrement the ticket count (minimum of 1). */
    @FXML
    private Button subtractButton;

    /** Button used to increment the ticket count. */
    @FXML
    private Button addButton;

    /**
     * Label displaying the formatted total price for the selected screening and
     * ticket quantity.
     */
    @FXML
    private Label amountLabel;

    /** The {@link Movie} for which tickets are being purchased. */
    private Movie aSelectedMovie;

    /**
     * The currently highlighted {@link Screening} from
     * {@link #movieScreeningListView}.
     */
    private Screening aSelectedScreening;

    /**
     * Reference to {@link MainPageViewController} used to verify the active
     * user's login status.
     */
    private MainPageViewController aMainPageController;

    /**
     * Sets the reference to {@link MainPageViewController} so user
     * authentication status can be checked during ticket purchase.
     *
     * @param mainPageController The active {@link MainPageViewController}
     * instance.
     */
    public void setMainPageController(MainPageViewController mainPageController) {
        this.aMainPageController = mainPageController;
    }

    /**
     * Initializes the controller after its root element has been completely
     * processed. Sets the default ticket quantity to 1 and attaches a selection
     * listener to {@link #movieScreeningListView} to recalculate the total
     * price when a screening is chosen.
     */
    @FXML
    public void initialize() {
        totalTicketsLabel.setText("1");

        movieScreeningListView.getSelectionModel().selectedItemProperty()
                .addListener((observable, previousScreening, selectedScreening) -> {
                    onScreeningHighlighted(selectedScreening);
                });
    }

    /**
     * Populates the view with the selected {@link Movie}'s poster, title, and
     * initial screening date and showtimes.
     *
     * @param movie The {@link Movie} to display.
     * @throws IllegalArgumentException If the movie's poster image resource
     * cannot be found on the classpath.
     */
    @FXML
    public void setMovie(Movie movie) {
        if (aMainPageController == null) {
            throw new IllegalStateException("Main page controller must be set before the selected movie");
        }

        this.aSelectedMovie = movie;
        String picturePath = movie.getMoviePicturePath();

        if (getClass().getResource(picturePath) == null) {
            throw new IllegalArgumentException("Image resource not found: " + picturePath);
        }

        moviePosterImageView.setImage(new Image(getClass().getResource(picturePath).toExternalForm()));
        movieTitleTextField.setText(movie.getTitle());

        ScreeningRepository screeningRepository = aMainPageController.getScreeningRepository();
        if (!movie.getScreenings(screeningRepository).isEmpty()) {
            LocalDate screeningDate = movie.getScreenings(screeningRepository).get(0).getDate();
            movieScreeingDatePicker.setValue(screeningDate);
            setShowtimes(movie, screeningDate);
        } else {
            movieScreeingDatePicker.setValue(null);
            setShowtimes(movie, null);
        }
    }

    /**
     * Decrements the ticket count by 1 (down to a minimum of 1) and updates the
     * total price.
     */
    @FXML
    public void onSubtractButtonClick() {
        int totalTickets = Integer.parseInt(totalTicketsLabel.getText());

        if (totalTickets == 1) {
            return;
        }

        totalTicketsLabel.setText(String.valueOf(totalTickets - 1));
        amountChange();
    }

    /**
     * Increments the ticket count by 1 and updates the total price.
     */
    @FXML
    public void onAddButtonClick() {
        int totalTickets = Integer.parseInt(totalTicketsLabel.getText());
        totalTicketsLabel.setText(String.valueOf(totalTickets + 1));
        amountChange();
    }

    /**
     * Updates {@link #aSelectedScreening} when the user selects a screening in
     * the list and triggers a price recalculation.
     *
     * @param screening The newly selected {@link Screening}, or {@code null} if
     * selection was cleared.
     */
    private void onScreeningHighlighted(Screening screening) {
        aSelectedScreening = screening;
        amountChange();
    }

    /**
     * Recalculates and formats the total ticket cost based on
     * {@link #aSelectedScreening}'s unit price and the current quantity in
     * {@link #totalTicketsLabel}. Clears {@link #amountLabel} if no screening
     * is selected.
     */
    private void amountChange() {
        if (aSelectedScreening == null) {
            amountLabel.setText("");
            return;
        }

        int totalTickets = Integer.parseInt(totalTicketsLabel.getText());
        BigDecimal totalAmount = aSelectedScreening.getPrice().multiply(BigDecimal.valueOf(totalTickets));
        amountLabel.setText(String.format("$%.2f", totalAmount));
    }

    /**
     * Retrieves and logs the currently selected date from
     * {@link #movieScreeingDatePicker}.
     *
     * @return The selected {@link LocalDate}, or {@code null} if no date is
     * chosen.
     */
    @FXML
    public LocalDate getDateFromDatePicker() {
        System.out.println("Date Picker value changed to: " + movieScreeingDatePicker.getValue());
        return movieScreeingDatePicker.getValue();
    }

    /**
     * Refreshes {@link #movieScreeningListView} whenever the user selects a new
     * date in {@link #movieScreeingDatePicker}.
     */
    @FXML
    public void onDatePickerDateChange() {
        setShowtimes(aSelectedMovie, movieScreeingDatePicker.getValue());
    }

    /**
     * Clears the current screening selection and populates
     * {@link #movieScreeningListView} with all {@link Screening} instances for
     * the given {@link Movie} matching {@code date}.
     *
     * @param movie The {@link Movie} whose screenings are being filtered.
     * @param date The {@link LocalDate} to filter screenings by.
     */
    private void setShowtimes(Movie movie, LocalDate date) {
        if (aMainPageController == null) {
            return;
        }

        movieScreeningListView.getItems().clear();
        movieScreeningListView.getSelectionModel().clearSelection();
        aSelectedScreening = null;
        amountChange();

        for (Screening screening : movie.getScreenings(aMainPageController.getScreeningRepository())) {
            if (screening.getDate().equals(date)) {
                movieScreeningListView.getItems().add(screening);
            }
        }
    }

    /**
     * Handles the Buy Ticket button click. Prompts unauthenticated users or
     * managers to log in as a customer, or displays an informational alert if a
     * customer is logged in.
     */
    @FXML
    public void onBuyTicketButtonClick() {
        try {
            if (aMainPageController.getCustomerTypeStatus() == 0 || aMainPageController.getCustomerTypeStatus() == 1) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Do you want to save your changes?");
                ButtonType loginButton = new ButtonType("Login");
                alert.getButtonTypes().setAll(ButtonType.CANCEL, loginButton);
                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == loginButton) {
                    openLoginWindow();
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Purchase Failed");
                alert.setHeaderText("Purchase Failed");
                alert.setContentText("This Feature Is not Implemented yet!.");
                alert.showAndWait();
            }
        } catch (Exception e) {
            System.err.println("Error occurred while processing the ticket purchase: " + e.getMessage());
        }
    }

    /**
     * Loads and displays the Login modal window ({@code LoginView.fxml}).
     */
    @FXML
    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();

            LoginViewController loginViewController = loader.getController();
            loginViewController.setMainStage((Stage) movieTitleTextField.getScene().getWindow());
            loginViewController.setMainPageController(aMainPageController);

            Stage stage = new Stage();
            stage.setTitle("Login!");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
