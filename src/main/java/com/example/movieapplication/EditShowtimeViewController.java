package com.example.movieapplication;

import java.math.BigDecimal;
import java.time.LocalTime;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.Screening;
import com.example.movieapplication.Model.ScreeningRepository;
import com.example.movieapplication.Model.ScreeningRoom;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Controller for the Add/Edit Showtime modal view in the movie application.
 * Handles creating new {@link Screening} instances or modifying the time, date,
 * and {@link ScreeningRoom} of existing screenings.
 *
 * @author Nathan Cliche
 */
public class EditShowtimeViewController {

    /** Text field for entering the screening hour in 24-hour format (00–23). */
    @FXML
    private TextField hourTextField;

    /** Text field for entering the screening minute (00–59). */
    @FXML
    private TextField minuteTextField;

    /**
     * Header text element displaying the current action (e.g., "Add Showtime"
     * or "Edit Showtime").
     */
    @FXML
    private Text editShowtimeText;

    /** Dropdown menu button for selecting the target {@link ScreeningRoom}. */
    @FXML
    private MenuButton showRoomMenuButton;

    /** Date picker control for choosing the screening date. */
    @FXML
    private DatePicker showTimeDatePicker;

    /**
     * The {@link Movie} associated with the screening being added or edited.
     */
    private Movie currentMovie;

    /**
     * The {@link Screening} being modified, or {@code null} if creating a new
     * showtime.
     */
    private Screening currentScreening;

    /**
     * The {@link ScreeningRoom} currently selected from
     * {@link #showRoomMenuButton}.
     */
    private ScreeningRoom selectedRoom;
    private ScreeningRepository screeningRepository;

    /**
     * Sets the header text displayed at the top of the showtime modal.
     *
     * @param text The title or header text to display (e.g., "Add Showtime" or
     * "Edit Showtime").
     */
    public void setCustomText(String text) {
        editShowtimeText.setText(text);
    }

    /**
     * Populates the controller with the target screening and parent movie
     * context. Should be called from {@link EditViewController} immediately
     * after loading the FXML. If {@code pScreening} is non-null, pre-fills the
     * time, date, and room fields for editing.
     *
     * @param pScreening The {@link Screening} to edit, or {@code null} when
     * adding a new showtime.
     * @param pMovie The parent {@link Movie} associated with this showtime.
     */
    public void setScreening(Screening pScreening, Movie pMovie, ScreeningRepository pScreeningRepository) {
        this.currentScreening = pScreening;
        this.currentMovie = pMovie;
        this.screeningRepository = pScreeningRepository;

        if (currentScreening != null) {
            LocalTime time = currentScreening.getTime();
            if (time != null) {
                hourTextField.setText(String.format("%02d", time.getHour()));
                minuteTextField.setText(String.format("%02d", time.getMinute()));
            }

            if (showTimeDatePicker != null && currentScreening.getDate() != null) {
                showTimeDatePicker.setValue(currentScreening.getDate());
            }

            if (currentScreening.getScreeningRoom() != null) {
                this.selectedRoom = currentScreening.getScreeningRoom();
                showRoomMenuButton.setText(selectedRoom.getScreeningRoomName());
            }
        }
    }

    /**
     * Initializes the controller after its root element has been completely
     * processed. Populates {@link #showRoomMenuButton} with 10 default
     * screening rooms ("Room 01" through "Room 10"), each configured with a
     * capacity of 100 seats.
     */
    @FXML
    public void initialize() {
        showRoomMenuButton.getItems().clear();

        for (int i = 1; i <= 10; i++) {
            String roomName = String.format("Room %02d", i);
            ScreeningRoom room = new ScreeningRoom(roomName, 100); // Default
                                                                   // capacity
                                                                   // 100
            MenuItem item = new MenuItem(roomName);

            item.setOnAction(_ -> {
                showRoomMenuButton.setText(roomName);
                this.selectedRoom = room;
            });

            showRoomMenuButton.getItems().add(item);
        }
    }

    /**
     * Validates user input for time, date, and room selection, then saves the
     * showtime. Updates {@link #currentScreening} in-place when in edit mode,
     * or registers a new {@link Screening} (with a default ticket price of
     * $12.50) in {@link ScreeningRepository} when in add mode, before closing
     * the modal window.
     *
     * @param actionEvent The event triggered by clicking the Submit button.
     */
    @FXML
    public void onSubmitButtonClick(ActionEvent actionEvent) {
        String hourString = hourTextField.getText();
        String minuteString = minuteTextField.getText();

        if (hourString == null || !hourString.matches("([01]\\d|2[0-3])") || minuteString == null
                || !minuteString.matches("[0-5]\\d")) {
            showErrorAlert("Invalid Time", "Please enter a valid time slot (HH: 00-23, MM: 00-59).");
            return;
        }

        if (showTimeDatePicker != null && showTimeDatePicker.getValue() == null) {
            showErrorAlert("Invalid Date", "Please select a screening date.");
            return;
        }

        if (selectedRoom == null) {
            showErrorAlert("Invalid Room", "Please select a screening room.");
            return;
        }

        String formattedTime = hourString + ":" + minuteString;
        String formattedDate = showTimeDatePicker.getValue().toString(); // "YYYY-MM-DD"

        if (currentScreening != null) {
            // EDIT MODE: Update existing Screening instance
            currentScreening.setUpdatedTime(formattedTime);
            currentScreening.setUpdatedDate(formattedDate);
            currentScreening.setScreeningRoom(selectedRoom);
        } else if (currentMovie != null) {
            // ADD MODE: register the new screening in the shared repository.
            Screening newScreening = screeningRepository.createScreening(currentMovie.getMovieID(), formattedDate,
                    formattedTime, BigDecimal.valueOf(12.50));
            newScreening.setScreeningRoom(selectedRoom);
        } else {
            showErrorAlert("No Movie Selected", "Please save the movie before adding showtimes.");
            return;
        }

        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    /**
     * Discards any unsubmitted changes and closes the showtime modal window.
     *
     * @param actionEvent The event triggered by clicking the Cancel button.
     */
    @FXML
    private void onCancelButtonClick(ActionEvent actionEvent) {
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
