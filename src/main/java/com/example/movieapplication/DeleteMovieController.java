package com.example.movieapplication;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.MovieRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

/**
 * Controller for the Delete Movie view in the movie application. Displays a
 * list of available movies and allows managers to permanently remove selected
 * {@link Movie} entries from {@link MovieRepository}.
 *
 * @author Owen Huxter
 */
public class DeleteMovieController {

    /**
     * List view displaying the titles of all movies currently in the
     * repository.
     */
    @FXML
    private ListView<String> movieListView;

    /**
     * Button used to close the delete movie window and return to the main page.
     */
    @FXML
    private Button backButton;

    /** Button used to confirm the deletion of the currently selected movie. */
    @FXML
    private Button confirmButton;

    /**
     * Reference to the {@link MainPageViewController} used to refresh the main
     * movie catalog upon closing.
     */
    private MainPageViewController mainPageController;

    /**
     * Sets the reference to the {@link MainPageViewController} so the main
     * movie catalog can be refreshed when this window closes.
     *
     * @param mainPageController The active {@link MainPageViewController}
     * instance.
     */
    public void setMainPageController(MainPageViewController mainPageController) {
        this.mainPageController = mainPageController;
        displayMovies();
    }

    /**
     * Initializes the controller after its root element has been completely
     * processed. Populates {@link #movieListView} with all current movies from
     * {@link MovieRepository}.
     */
    @FXML
    public void initialize() {
        displayMovies();
    }

    /**
     * Clears and repopulates {@link #movieListView} with the titles of all
     * {@link Movie} objects currently stored in {@link MovieRepository}.
     */
    private void displayMovies() {
        movieListView.getItems().clear();
        if (mainPageController == null) {
            return;
        }
        for (Movie movie : mainPageController.getMovieRepository().getMovieList()) {
            movieListView.getItems().add(movie.getTitle());
        }
    }

    /**
     * Refreshes the movie list on the main page (if a controller reference is
     * present) and closes the Delete Movie window.
     *
     */
    @FXML
    public void onBackButtonClick() {
        if (mainPageController != null) {
            mainPageController.refreshMovieList();
        }

        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Deletes the currently selected {@link Movie} from {@link MovieRepository}
     * and refreshes {@link #movieListView}. Does nothing if no movie is
     * selected.
     *
     */
    @FXML
    public void onConfirmButtonClick() {
        if (mainPageController == null) {
            return;
        }

        String selectedMovieTitle = movieListView.getSelectionModel().getSelectedItem();
        if (selectedMovieTitle != null) {
            Movie movieToDelete = mainPageController.getMovieRepository().getMovieByTitle(selectedMovieTitle);
            if (movieToDelete != null) {
                mainPageController.getMovieRepository().removeMovie(movieToDelete);
                mainPageController.getScreeningRepository().removeScreeningsForMovie(movieToDelete.getMovieID());
                displayMovies();
            }
        }
    }
}
