package com.example.movieapplication;

import java.io.File;
import java.io.IOException;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.MovieRepository;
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
    private String selectedPosterPath;
    private boolean isNewMovie = false;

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
        this.isNewMovie = (pMovie == null);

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

                        EditShowtimeViewController controller = fxmlLoader.getController();
                        controller.setCustomText("Edit Showtime");
                        controller.setScreening(selectedScreening, currentMovie);

                        Stage newStage = new Stage();
                        newStage.setScene(new Scene(root));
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
        // Create a draft movie early so it gets a valid MovieID from MovieRepository
        if (currentMovie == null) {
            String title = (titleTextField.getText() == null || titleTextField.getText().isBlank())
                    ? "Untitled"
                    : titleTextField.getText().trim();

            currentMovie = new Movie(title, "Drama", 120.0f);
            MovieRepository.getInstance().addMovieToList(currentMovie);
        }

        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("EditShowtimeView.fxml"));
        Parent root = fxmlLoader.load();

        EditShowtimeViewController controller = fxmlLoader.getController();
        controller.setCustomText("Add Showtime");
        controller.setScreening(null, currentMovie);

        Stage newStage = new Stage();
        newStage.setTitle("Add Showtime");
        newStage.setScene(new Scene(root));
        newStage.showAndWait();

        showTimeList.setAll(ScreeningRepository.getInstance().getScreeningsForMovie(currentMovie.getMovieID()));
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

        if (titleString != null && !titleString.isBlank()) {
            if (currentMovie == null) {
                // Create new movie and add to repository
                currentMovie = new Movie(titleString.trim(), "Drama", 120.0f);
                MovieRepository.getInstance().addMovieToList(currentMovie);
            } else {
                currentMovie.setUpdatedTitle(titleString.trim());
            }

            // Only set subtitle if non-blank to avoid IllegalArgumentException
            if (subtitleString != null && !subtitleString.isBlank()) {
                currentMovie.setSubtitle(subtitleString.trim());
            }

            // Set poster path (uses a fallback path if none selected so MainPageView doesn't crash)
            if (selectedPosterPath != null) {
                currentMovie.setMoviePicturePath(selectedPosterPath);
            } else if (currentMovie.getMoviePicturePath() == null) {
                currentMovie.setMoviePicturePath("/com/example/movieapplication/images/interstellar.png");
            }

            ScreeningRepository.getInstance().replaceScreeningsForMovie(currentMovie.getMovieID(), showTimeList);
        }

        if (mainController != null) {
            mainController.setCustomerType(isManager, isCustomer);
            mainController.refreshMovieList();
        }

        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    public void onCancelButtonClick(ActionEvent actionEvent) {
        // Remove the draft movie if the user added showtimes and then clicked Cancel
        if (isNewMovie && currentMovie != null) {
            MovieRepository.getInstance().removeMovie(currentMovie);
        }

        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void onEditPosterButtonClick(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose an Image");

        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg",
                "*.jpeg", "*.gif", "*.bmp");
        fileChooser.getExtensionFilters().add(imageFilter);

        Window ownerWindow = ((Node) actionEvent.getSource()).getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(ownerWindow);

        if (selectedFile != null) {
            selectedPosterPath = selectedFile.toURI().toString();
            Image image = new Image(selectedPosterPath);
            posterImageView.setImage(image);
        }
    }
}
