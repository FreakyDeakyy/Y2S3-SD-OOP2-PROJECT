package com.example.movieapplication;

import com.example.movieapplication.Model.Screening;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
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

    private Screening currentScreening;

    @FXML
    public void initialize() {
        // Clear any placeholder items added in Scene Builder
        showRoomMenuButton.getItems().clear();

        for (int i = 1; i <= 10; i++) {
            String roomNumber = String.format("%02d", i);
            MenuItem item = new MenuItem(roomNumber);

            // Handle clicking each individual room number
            item.setOnAction(_ -> {
                showRoomMenuButton.setText(roomNumber);
                handleRoomSelection(roomNumber);
            });

            showRoomMenuButton.getItems().add(item);
        }
    }

    private void handleRoomSelection(String roomNumber) {
        System.out.println("Selected room: " + roomNumber);
    }

    @FXML
    public void onSubmitButtonClick() {
        String hourString = hourTextField.getText();
        String minuteString = minuteTextField.getText();

        if (hourString != null && hourString.matches("([01]\\d|2[0-3])") && minuteString != null
                && minuteString.matches("[0-5]\\d")) {
            //currentScreening = new Screening(aMovie.getMovieID, FROM DATEPICKER, hourString + ":" + minuteString, 1000);

        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Time");
            alert.setHeaderText(null);
            alert.setContentText("Please enter a valid time slot.");
            alert.showAndWait();
        }

    }

    @FXML
    private void onCancelButtonClick(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}
