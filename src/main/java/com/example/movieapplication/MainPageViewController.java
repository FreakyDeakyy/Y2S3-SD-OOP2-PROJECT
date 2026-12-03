package com.example.movieapplication;

import java.io.IOException;
import java.util.List;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.TestingHelper;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class MainPageViewController {

    @FXML
    private Button loginSignupButton;

    @FXML
    private ImageView leftMovieImageView;

    @FXML
    private ImageView middleMovieImageView;

    @FXML
    private ImageView rightMovieImageView;

    @FXML
    private Label leftMovieTitleLabel;

    @FXML
    private Label middleMovieTitleLabel;

    @FXML
    private Label rightMovieTitleLabel;

    @FXML
    private Label leftMovieShowtimeLabel;

    @FXML
    private Label middleMovieShowtimeLabel;

    @FXML
    private Label rightMovieShowtimeLabel;

    private List<Movie> movieList = Movie.getMovieList();

    private int currentMovieIndex = 0;

    @FXML
    public void initialize() {
        TestingHelper.testAll();
        displayMovieList();
    }

    private void displayMovieList() {
        leftMovieImageView.setImage(new Image(
                getClass().getResource(movieList.get(currentMovieIndex).getMoviePicturePath()).toExternalForm()));
        middleMovieImageView.setImage(new Image(
                getClass().getResource(movieList.get(currentMovieIndex + 1).getMoviePicturePath()).toExternalForm()));
        rightMovieImageView.setImage(new Image(
                getClass().getResource(movieList.get(currentMovieIndex + 2).getMoviePicturePath()).toExternalForm()));

        leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
        middleMovieTitleLabel.setText(movieList.get(currentMovieIndex + 1).getTitle());
        rightMovieTitleLabel.setText(movieList.get(currentMovieIndex + 2).getTitle());

        leftMovieShowtimeLabel.setText("7:00 PM");
        middleMovieShowtimeLabel.setText("8:30 PM");
        rightMovieShowtimeLabel.setText("9:00 PM");

    }

    @FXML
    private void onRightMovieArrowButtonClick(ActionEvent event) {

    }

    @FXML
    private void onLeftMovieArrowButtonClick(ActionEvent event) {

    }

    @FXML
    public void loginSignupButtonClick() {
        System.out.println("Login/Signup button clicked!");
        openLoginWindow();
    }

    @FXML
    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();

            LoginViewController loginViewController = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Login!");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
