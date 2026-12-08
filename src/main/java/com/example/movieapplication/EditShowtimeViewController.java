package com.example.movieapplication;

import java.math.BigDecimal;
import java.time.LocalTime;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.Screening;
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

public class EditShowtimeViewController {
    @FXML
    private TextField hourTextField;

    @FXML
    private TextField minuteTextField;

    @FXML
    private Text editShowtimeText;

    @FXML
    private MenuButton showRoomMenuButton;

    @FXML
    private DatePicker showTimeDatePicker;

    private Movie currentMovie;
    private Screening currentScreening;
    private ScreeningRoom selectedRoom;

    public void setCustomText(String text) {
        editShowtimeText.setText(text);
    }

    /**
     * Call this method from EditViewController right after fxmlLoader.load()
     */
    public void setScreening(Screening pScreening, Movie pMovie) {
        this.currentScreening = pScreening;
        this.currentMovie = pMovie;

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
            // ADD MODE: Screening constructor automatically adds itself to Screening.screeningList
            // Adjust BigDecimal.valueOf(12.50) if you have a price input field
            Screening newScreening = new Screening(
                    currentMovie.getMovieID(),
                    formattedDate,
                    formattedTime,
                    BigDecimal.valueOf(12.50)
            );
            newScreening.setScreeningRoom(selectedRoom);
        } else {
            showErrorAlert("No Movie Selected", "Please save the movie before adding showtimes.");
            return;
        }

        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onCancelButtonClick(ActionEvent actionEvent) {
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
