package com.example.movieapplication;

import java.io.File;
import java.io.IOException;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.Screening;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

public class EditViewController {
    @FXML
    private TextArea subtitleTextArea;

    @FXML
    private TextField titleTextField;

    @FXML
    private ListView<Screening> showTimeListView;

    @FXML
    private ImageView posterImageView;

    private ObservableList<Screening> showTimeList;
    private Movie currentMovie;

    public void setMovie(Movie pMovie) {
        this.currentMovie = pMovie;

        if (currentMovie != null) {
            titleTextField.setText(currentMovie.getTitle());

            if (currentMovie.getSubtitle() != null) {
                subtitleTextArea.setText(currentMovie.getSubtitle());
            }

            // Populate showtime
            showTimeList.setAll(currentMovie.getScreenings());
        }
    }

    @FXML
    public void initialize() {
        showTimeList = showTimeListView.getItems();

        showTimeListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && event.getButton() == MouseButton.PRIMARY) {
                Screening selectedScreening = showTimeListView.getSelectionModel().getSelectedItem();
                if (selectedScreening != null) {
                    try {
                        FXMLLoader fxmlLoader = new FXMLLoader(
                                MovieApplication.class.getResource("EditShowtimeView.fxml"));
                        Parent root = fxmlLoader.load();

                        // Pass the selected Screening to
                        // EditShowtimeViewController
                        EditShowtimeViewController controller = fxmlLoader.getController();
                        controller.setScreening(selectedScreening);

                        Stage newStage = new Stage();
                        newStage.setScene(new Scene(root));

                        // Wait for EditShowtimeView to close, then refresh the
                        // ListView
                        newStage.showAndWait();
                        showTimeListView.refresh();

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    @FXML
    public void onAddShowTimeButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("AddView.fxml"));
        Parent root = fxmlLoader.load();
        Stage newStage = new Stage();
        newStage.setScene(new Scene(root));
        newStage.show();
    }

    @FXML
    public void onRemoveShowTimeButtonClick() {
        Object item = showTimeListView.getSelectionModel().getSelectedItem();
        if (item != null) {
            showTimeList.remove(item);
        }
    }

    @FXML
    public void onSaveButtonClick() {
        String subtitleString = subtitleTextArea.getText();
        String titleString = titleTextField.getText();

        if (titleString != null && !titleString.trim().isEmpty()) {
            currentMovie.setUpdatedTitle(titleString);
            currentMovie.setSubtitle(subtitleString);
        }

        // TODO: Change which type of customer is logged in to determine which
        // page gets shown. I need it to return a value to my
        // MainPageViewController when it closes, it should just be calling
        // MainPageViewController's method to refresh the list of movies, i
        // think it will look like
        // "MainPageViewController.setCustomerType(boolean isManager, boolean
        // isCustomer)" and then it will refresh the list of movies based on
        // that value.
    }

    @FXML
    public void onCancelButtonClick(ActionEvent actionEvent) {
        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void onEditPosterButtonClick(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose an Image");

        // Restrict file selection to image formats only
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg",
                "*.jpeg", "*.gif", "*.bmp");
        fileChooser.getExtensionFilters().add(imageFilter);

        // Grab the current window directly from the button that was clicked
        Window ownerWindow = ((Node) actionEvent.getSource()).getScene().getWindow();

        // Open the file explorer dialog
        File selectedFile = fileChooser.showOpenDialog(ownerWindow);

        // Load and display the image if the user didn't cancel
        if (selectedFile != null) {
            Image image = new Image(selectedFile.toURI().toString());
            posterImageView.setImage(image);
        }

    }
}