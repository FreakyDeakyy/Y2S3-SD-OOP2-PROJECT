package com.example.movieapplication;

import com.example.movieapplication.Model.Movie;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;

public class DeleteMovieController {
    @FXML
    private ListView<String> movieListView;

    @FXML
    private Button cancelButton;

    @FXML
    private Button submitButton;

    @FXML
    private Button confirmButton;

    public void initialize() {
        displayMovies();
    }

    private void displayMovies() {
        movieListView.getItems().clear();
        for (Movie movie : Movie.getMovieList()) {
            movieListView.getItems().add(movie.getTitle());
        }
    }
}
