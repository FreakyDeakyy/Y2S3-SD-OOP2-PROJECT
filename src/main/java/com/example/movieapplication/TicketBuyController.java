package com.example.movieapplication;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.Screening;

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

public class TicketBuyController {

    @FXML
    private ImageView moviePosterImageView;

    @FXML
    private TextField movieTitleTextField;

    @FXML
    private ListView<Screening> movieScreeningListView;

    @FXML
    private DatePicker movieScreeingDatePicker;

    @FXML
    private Label totalTicketsLabel;

    @FXML
    private Button subtractButton;

    @FXML
    private Button addButton;

    @FXML
    private Label amountLabel;

    private Movie aSelectedMovie;
    private Screening aSelectedScreening;
    private MainPageViewController aMainPageController;

    public void setMainPageController(MainPageViewController mainPageController) {
        this.aMainPageController = mainPageController;
    }

    @FXML
    public void initialize() {
        totalTicketsLabel.setText("1");

        movieScreeningListView.getSelectionModel().selectedItemProperty()
                .addListener((observable, previousScreening, selectedScreening) -> {
                    onScreeningHighlighted(selectedScreening);
                });
    }

    @FXML
    public void setMovie(Movie movie) {
        this.aSelectedMovie = movie;
        String picturePath = movie.getMoviePicturePath();

        if (getClass().getResource(picturePath) == null) {
            throw new IllegalArgumentException("Image resource not found: " + picturePath);
        }

        moviePosterImageView.setImage(new Image(getClass().getResource(picturePath).toExternalForm()));
        movieTitleTextField.setText(movie.getTitle());

        if (!movie.getScreenings().isEmpty()) {
            LocalDate screeningDate = movie.getScreenings().get(0).getDate();
            movieScreeingDatePicker.setValue(screeningDate);
            setShowtimes(movie, screeningDate);
        } else {
            movieScreeingDatePicker.setValue(null);
            setShowtimes(movie, null);
        }
    }

    @FXML
    public void onSubtractButtonClick() {
        int totalTickets = Integer.parseInt(totalTicketsLabel.getText());

        if (totalTickets == 1) {
            return;
        }

        totalTicketsLabel.setText(String.valueOf(totalTickets - 1));
        amountChange();
    }

    @FXML
    public void onAddButtonClick() {
        int totalTickets = Integer.parseInt(totalTicketsLabel.getText());
        totalTicketsLabel.setText(String.valueOf(totalTickets + 1));
        amountChange();
    }

    private void onScreeningHighlighted(Screening screening) {
        aSelectedScreening = screening;
        amountChange();
    }

    private void amountChange() {
        if (aSelectedScreening == null) {
            amountLabel.setText("");
            return;
        }

        int totalTickets = Integer.parseInt(totalTicketsLabel.getText());
        BigDecimal totalAmount = aSelectedScreening.getPrice().multiply(BigDecimal.valueOf(totalTickets));
        amountLabel.setText(String.format("$%.2f", totalAmount));
    }

    @FXML
    public LocalDate getDateFromDatePicker() {
        System.out.println("Date Picker value changed to: " + movieScreeingDatePicker.getValue());
        return movieScreeingDatePicker.getValue();
    }

    @FXML
    public void onDatePickerDateChange() {
        setShowtimes(aSelectedMovie, movieScreeingDatePicker.getValue());
    }

    private void setShowtimes(Movie movie, LocalDate date) {
        movieScreeningListView.getItems().clear();
        movieScreeningListView.getSelectionModel().clearSelection();
        aSelectedScreening = null;
        amountChange();

        for (Screening screening : movie.getScreenings()) {
            if (screening.getDate().equals(date)) {
                movieScreeningListView.getItems().add(screening);
            }
        }
    }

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

    @FXML
    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Login!");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
