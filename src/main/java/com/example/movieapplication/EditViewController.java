package com.example.movieapplication;

import java.io.File;
import java.io.IOException;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.Screening;
import com.example.movieapplication.Model.ScreeningRepository;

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
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

public class EditViewController {
    @FXML
    private TextArea subtitleTextArea;

    @FXML
    private TextField titleTextField;

    @FXML
    private Text editMovieText;

    @FXML
    private ListView<Screening> showTimeListView;

    @FXML
    private ImageView posterImageView;

    private ObservableList<Screening> showTimeList;
    private Movie currentMovie;

    private MainPageViewController mainController;
    private boolean isManager;
    private boolean isCustomer;

    public void setCustomText(String text) {
        editMovieText.setText(text);
    }

    public void setMovie(Movie pMovie, MainPageViewController mainController, boolean isManager, boolean isCustomer) {
        this.currentMovie = pMovie;
        this.mainController = mainController;
        this.isManager = isManager;
        this.isCustomer = isCustomer;

        if (currentMovie != null) {
            titleTextField.setText(currentMovie.getTitle());
            if (currentMovie.getSubtitle() != null) {
                subtitleTextArea.setText(currentMovie.getSubtitle());
            }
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

                        // Pass the selected Screening and Movie to
                        // EditShowtimeViewController
                        EditShowtimeViewController controller = fxmlLoader.getController();
                        controller.setCustomText("Edit Showtime");
                        controller.setScreening(selectedScreening, currentMovie);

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
        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("EditShowtimeView.fxml"));
        Parent root = fxmlLoader.load();

        EditShowtimeViewController controller = fxmlLoader.getController();
        controller.setCustomText("Add Showtime");
        controller.setScreening(null, currentMovie);

        Stage newStage = new Stage();
        newStage.setTitle("Add Showtime");
        newStage.setScene(new Scene(root));
        newStage.showAndWait();

        // Refresh the ListView from Screening's static list (or
        // currentMovie.getScreenings())
        if (currentMovie != null) {
            showTimeList.setAll(ScreeningRepository.getInstance().getScreeningsForMovie(currentMovie.getMovieID()));
        }
    }

    @FXML
    public void onRemoveShowTimeButtonClick() {
        Screening screening = showTimeListView.getSelectionModel().getSelectedItem();
        if (screening != null) {
            showTimeList.remove(screening);
        }
    }

    @FXML
    public void onSaveButtonClick(ActionEvent actionEvent) {
        String subtitleString = subtitleTextArea.getText();
        String titleString = titleTextField.getText();

        if (titleString != null && !titleString.trim().isEmpty()) {
            currentMovie.setUpdatedTitle(titleString);
            currentMovie.setSubtitle(subtitleString);
            ScreeningRepository.getInstance().replaceScreeningsForMovie(currentMovie.getMovieID(), showTimeList);
        }

        // Notify the MainPageViewController instance and refresh its UI
        if (mainController != null) {
            mainController.setCustomerType(isManager, isCustomer);
        }

        // Close the Edit window
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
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