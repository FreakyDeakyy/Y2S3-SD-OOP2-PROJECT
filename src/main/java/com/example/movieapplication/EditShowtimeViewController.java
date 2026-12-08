package com.example.movieapplication;

import java.time.LocalTime;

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
import javafx.stage.Stage;

public class EditShowtimeViewController {
    @FXML
    private TextField hourTextField;

    @FXML
    private TextField minuteTextField;

    @FXML
    private MenuButton showRoomMenuButton;

    @FXML
    private DatePicker showTimeDatePicker;

    private Screening currentScreening;
    private ScreeningRoom selectedRoom;

    /**
     * Call this method from EditViewController right after fxmlLoader.load()
     */
    public void setScreening(Screening pScreening) {
        this.currentScreening = pScreening;

        if (currentScreening != null) {
            // Pre-fill hour and minute
            LocalTime time = currentScreening.getTime();
            if (time != null) {
                hourTextField.setText(String.format("%02d", time.getHour()));
                minuteTextField.setText(String.format("%02d", time.getMinute()));
            }

            // Pre-fill DatePicker
            if (showTimeDatePicker != null && currentScreening.getDate() != null) {
                showTimeDatePicker.setValue(currentScreening.getDate());
            }

            // Pre-fill selected room (if getScreeningRoom() is added to
            // Screening)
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

        if (currentScreening != null) {
            // Update existing Screening instance
            currentScreening.setUpdatedTime(hourString + ":" + minuteString);

            if (showTimeDatePicker != null && showTimeDatePicker.getValue() != null) {
                // Screening.setDate expects a String in "YYYY-MM-DD" format
                currentScreening.setUpdatedDate(showTimeDatePicker.getValue().toString());
            }

            if (selectedRoom != null) {
                currentScreening.setScreeningRoom(selectedRoom);
            }
        }

        // Close window after saving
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
