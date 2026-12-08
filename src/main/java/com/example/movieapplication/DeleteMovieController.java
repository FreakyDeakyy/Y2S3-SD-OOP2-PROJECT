package com.example.movieapplication;

import com.example.movieapplication.Model.Movie;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class DeleteMovieController {
    @FXML
    private ListView<String> movieListView;

    @FXML
    private Button backButton;

    @FXML
    private Button confirmButton;

    private MainPageViewController mainPageController;

    public void setMainPageController(MainPageViewController mainPageController) {
        this.mainPageController = mainPageController;
    }

    @FXML
    public void initialize() {
        displayMovies();
    }

    private void displayMovies() {
        movieListView.getItems().clear();
        for (Movie movie : Movie.getMovieList()) {
            movieListView.getItems().add(movie.getTitle());
        }
    }

    @FXML
    public void onBackButtonClick(ActionEvent event) {
        if (mainPageController != null) {
            mainPageController.refreshMovieList();
        }

        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void onConfirmButtonClick(ActionEvent event) {
        String selectedMovieTitle = movieListView.getSelectionModel().getSelectedItem();
        if (selectedMovieTitle != null) {
            Movie movieToDelete = Movie.getMovieByTitle(selectedMovieTitle);
            if (movieToDelete != null) {
                Movie.removeMovie(movieToDelete);
                displayMovies(); // Refresh the list after deletion
            }
        }
    }
}
