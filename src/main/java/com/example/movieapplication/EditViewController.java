package com.example.movieapplication;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.MovieRepository;
import com.example.movieapplication.Model.Screening;
import com.example.movieapplication.Model.ScreeningRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListCell;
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

/**
 * Controller for the Edit Movie view in the movie application. Handles creating
 * new movies, editing existing movie details (title, genre, subtitle, poster),
 * and managing associated showtimes.
 *
 * @author Nathan Cliche
 */
public class EditViewController {

    /**
     * Text area for entering or editing the movie's subtitle or description.
     */
    @FXML
    private TextArea subtitleTextArea;

    /** Text field for entering or editing the movie's title. */
    @FXML
    private TextField titleTextField;

    /** Text field for entering or editing the movie's genre. */
    @FXML
    private TextField genreTextField;

    /**
     * Header text element displaying the current action (e.g., "Add Movie" or
     * "Edit Movie").
     */
    @FXML
    private Text editMovieText;

    /**
     * List view displaying the scheduled screenings associated with the movie.
     */
    @FXML
    private ListView<Screening> showTimeListView;

    /** Image view displaying the preview of the selected movie poster. */
    @FXML
    private ImageView posterImageView;

    /**
     * Observable list backing {@link #showTimeListView} for dynamic UI updates.
     */
    private ObservableList<Screening> showTimeList = FXCollections.observableArrayList();


    /** The {@link Movie} instance currently being created or modified. */
    private Movie currentMovie;

    /**
     * URI string pointing to the newly selected poster image file, if changed.
     */
    private String selectedPosterPath;

    /**
     * Flag indicating whether the controller is creating a new movie rather
     * than editing an existing one.
     */
    private boolean isNewMovie = false;

    /**
     * Reference to the main page controller used to refresh the movie catalog
     * upon saving.
     */
    private MainPageViewController mainController;

    /** Flag indicating whether the active user has manager permissions. */
    private boolean isManager;

    /** Flag indicating whether the active user has customer permissions. */
    private boolean isCustomer;

    /**
     * Snapshot of the movie's original screenings used to roll back changes if
     * canceled.
     */
    private final List<Screening> originalScreenings = new ArrayList<>();

    /**
     * Sets the header text displayed at the top of the edit view.
     *
     * @param text The title or header text to display (e.g., "Add Movie" or
     * "Edit Movie").
     */
    public void setCustomText(String text) {
        editMovieText.setText(text);
    }

    /**
     * Populates the controller with movie data and user context. If
     * {@code pMovie} is {@code null}, the controller initializes in "new movie"
     * mode.
     *
     * @param pMovie The {@link Movie} to edit, or {@code null} if creating a
     * new movie.
     * @param mainController Reference to the {@link MainPageViewController} to
     * refresh the UI upon saving.
     * @param isManager {@code true} if the current user has manager privileges.
     * @param isCustomer {@code true} if the current user is a customer.
     */
    public void setMovie(Movie pMovie, MainPageViewController mainController, boolean isManager, boolean isCustomer) {
        this.currentMovie = pMovie;
        this.mainController = mainController;
        this.isManager = isManager;
        this.isCustomer = isCustomer;
        this.isNewMovie = (pMovie == null);

        if (currentMovie != null) {
            titleTextField.setText(currentMovie.getTitle());
            if (currentMovie.getGenre() != null) {
                genreTextField.setText(currentMovie.getGenre());
            }
            if (currentMovie.getSubtitle() != null) {
                subtitleTextArea.setText(currentMovie.getSubtitle());
            }

            // Clone the original screenings before any edits occur
            originalScreenings.clear();
            for (Screening s : currentMovie.getScreenings(mainController.getScreeningRepository())) {
                originalScreenings.add(new Screening(s));
            }

            showTimeList.setAll(currentMovie.getScreenings(mainController.getScreeningRepository()));
        }
    }

    /**
     * Initializes the controller class after its root element has been
     * completely processed. Binds the observable list to the showtime
     * {@link ListView} and sets up a double-click listener to edit existing
     * {@link Screening} entries.
     *
     * @throws RuntimeException If the {@code EditShowtimeView.fxml} file cannot
     * be loaded.
     */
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
                        controller.setScreening(selectedScreening, currentMovie,
                                mainController.getScreeningRepository());

                        Stage newStage = new Stage();
                        newStage.setScene(new Scene(root));
                        newStage.setTitle("Edit Showtime");
                        newStage.showAndWait();
                        showTimeListView.refresh();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }


    /**
     * Opens the Add Showtime modal window to attach a new {@link Screening} to
     * the current movie. If no movie exists yet, a draft {@link Movie} is
     * created and registered in {@link MovieRepository} to generate a valid
     * movie ID. Otherwise, syncs pending UI removals to
     * {@link ScreeningRepository} before opening the modal.
     *
     * @throws IOException If the {@code EditShowtimeView.fxml} file cannot be
     * loaded.
     */
    @FXML
    public void onAddShowTimeButtonClick() throws IOException {
        if (currentMovie == null) {
            String title = (titleTextField.getText() == null || titleTextField.getText().isBlank()) ? "Untitled"
                    : titleTextField.getText().trim();
            String genre = (genreTextField.getText() == null || genreTextField.getText().isBlank()) ? "Untitled"
                    : genreTextField.getText().trim();
            currentMovie = mainController.getMovieRepository().createMovie(title, genre, 120.0f);
        } else {
            // Sync any UI removals before the child modal queries/adds to
            // ScreeningRepository
            mainController.getScreeningRepository().replaceScreeningsForMovie(currentMovie.getMovieID(), showTimeList);
        }

        FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("EditShowtimeView.fxml"));
        Parent root = fxmlLoader.load();
        EditShowtimeViewController controller = fxmlLoader.getController();
        controller.setCustomText("Add Showtime");
        controller.setScreening(null, currentMovie, mainController.getScreeningRepository());

        Stage newStage = new Stage();
        newStage.setTitle("Add Showtime");
        newStage.setScene(new Scene(root));
        newStage.showAndWait();

        showTimeList.setAll(mainController.getScreeningRepository().getScreeningsForMovie(currentMovie.getMovieID()));
    }

    /**
     * Removes the currently selected {@link Screening} from the showtime list
     * view. Does nothing if no item is selected.
     */
    @FXML
    public void onRemoveShowTimeButtonClick() {
        Screening screening = showTimeListView.getSelectionModel().getSelectedItem();
        if (screening != null) {
            showTimeList.remove(screening);
        }
    }

    /**
     * Validates and saves changes to the {@link Movie} and its associated
     * screenings, refreshes the main page view, and closes the current window.
     * Assigns a default fallback poster image if none was selected.
     *
     * @param actionEvent The event triggered by clicking the Save button.
     */
    @FXML
    public void onSaveButtonClick(ActionEvent actionEvent) {
        String subtitleString = subtitleTextArea.getText();
        String titleString = titleTextField.getText();
        String genreString = genreTextField.getText();

        if (titleString != null && !titleString.isBlank()) {
            if (currentMovie == null) {
                // Create new movie and add to repository
                currentMovie = mainController.getMovieRepository().createMovie(titleString.trim(), genreString.trim(),
                        120.0f);
            } else {
                currentMovie.setUpdatedTitle(titleString.trim());
                if (genreString != null && !genreString.isBlank()) {
                    currentMovie.setGenre(genreString.trim());
                }
            }

            // Only set subtitle if non-blank to avoid IllegalArgumentException
            if (subtitleString != null && !subtitleString.isBlank()) {
                currentMovie.setSubtitle(subtitleString.trim());
            }

            // Set poster path (uses a fallback path if none selected so
            // MainPageView doesn't crash)
            if (selectedPosterPath != null) {
                currentMovie.setMoviePicturePath(selectedPosterPath);
            } else if (currentMovie.getMoviePicturePath() == null) {
                currentMovie.setMoviePicturePath("/com/images/default.png");
            }

            mainController.getScreeningRepository().replaceScreeningsForMovie(currentMovie.getMovieID(), showTimeList);
        }

        if (mainController != null) {
            mainController.setCustomerType(isManager, isCustomer);
            mainController.refreshMovieList();
        }

        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    /**
     * Discards unsaved changes, restores original screenings in
     * {@link ScreeningRepository}, and closes the edit window. If a draft movie
     * was created during a "new movie" session, its screenings are cleared and
     * the movie is removed from {@link MovieRepository}.
     *
     * @param actionEvent The event triggered by clicking the Cancel button.
     */
    @FXML
    public void onCancelButtonClick(ActionEvent actionEvent) {
        if (currentMovie != null) {
            if (isNewMovie) {
                mainController.getScreeningRepository().replaceScreeningsForMovie(currentMovie.getMovieID(),
                        new ArrayList<>());
                mainController.getMovieRepository().removeMovie(currentMovie);
            } else {
                mainController.getScreeningRepository().replaceScreeningsForMovie(currentMovie.getMovieID(),
                        originalScreenings);
            }
        }

        Node source = (Node) actionEvent.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    /**
     * Opens a native {@link FileChooser} dialog allowing the user to select an
     * image file for the movie poster, and previews the chosen image in
     * {@code posterImageView}.
     *
     * @param actionEvent The event triggered by clicking the Edit Poster
     * button.
     */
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
