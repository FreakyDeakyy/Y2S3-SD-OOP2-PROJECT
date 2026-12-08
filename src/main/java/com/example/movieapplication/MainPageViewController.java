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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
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

    @FXML
    private Button leftMovieArrowButton;
    @FXML
    private Button rightMovieArrowButton;
    @FXML
    private Button leftMovieEditButton;
    @FXML
    private Button middleMovieEditButton;
    @FXML
    private Button rightMovieEditButton;

    @FXML
    private Button signOutButton;

    @FXML
    private Button createNewMovieButton;

    @FXML
    private Button leftEditMovieButton;

    @FXML

    private Button middleEditMovieButton;

    @FXML
    private Button rightEditMovieButton;

    @FXML
    private VBox leftMovieVBox;

    @FXML
    private VBox middleMovieVBox;

    @FXML
    private VBox rightMovieVBox;

    private List<Movie> movieList = Movie.getMovieList();

    private int currentMovieIndex = 0;

    private static boolean isManagerLoggedIn = false; // Track if a manager is
                                                      // logged
    // in

    private static boolean isCustomerLoggedIn = false; // Track if a customer is
                                                       // logged
    // in

    @FXML
    public void initialize() {
        TestingHelper.testAll();
        showAppropriateButtons();
        displayMovieList();
    }

    @FXML
    void onMovieCardClick(MouseEvent event) {
        VBox clickedMovieCard = (VBox) event.getSource();

        int clickedIndex = -1;
        if (clickedMovieCard == leftMovieVBox) {
            clickedIndex = currentMovieIndex;
        } else if (clickedMovieCard == middleMovieVBox) {
            clickedIndex = currentMovieIndex + 1;
        } else if (clickedMovieCard == rightMovieVBox) {
            clickedIndex = currentMovieIndex + 2;
        }

        if (clickedIndex != -1 && clickedIndex < movieList.size()) {
            Movie selectedMovie = movieList.get(clickedIndex);
            openBuyTicketMenu(movieList.get(selectedMovie.getMovieID() - 1));
        }
    }

    private void openBuyTicketMenu(Movie movie) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("TicketBuyView.fxml"));
            Parent root = loader.load();

            TicketBuyController TicketBuyController = loader.getController();
            TicketBuyController.setMovie(movie);

            Stage stage = new Stage();
            stage.setTitle("Buy Ticket");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAppropriateButtons() {
        if (isManagerLoggedIn) {
            loginSignupButton.setVisible(false);
            signOutButton.setVisible(true);
            createNewMovieButton.setVisible(true);
            leftEditMovieButton.setVisible(true);
            middleEditMovieButton.setVisible(true);
            rightEditMovieButton.setVisible(true);
        } else if (isCustomerLoggedIn) {
            loginSignupButton.setVisible(false);
            signOutButton.setVisible(true);
            createNewMovieButton.setVisible(false);
        } else {
            loginSignupButton.setVisible(true);
            signOutButton.setVisible(false);
            createNewMovieButton.setVisible(false);
        }
    }

    private void changeArrowButtonVisibility() {
        if (currentMovieIndex == 0) {
            leftMovieArrowButton.setDisable(true);
        } else {
            leftMovieArrowButton.setDisable(false);
        }

        if (currentMovieIndex + 3 >= movieList.size()) {
            rightMovieArrowButton.setDisable(true);
        } else {
            rightMovieArrowButton.setDisable(false);
        }
    }

    public void setCustomerType(boolean isManager, boolean isCustomer) {
        this.isManagerLoggedIn = isManager;
        this.isCustomerLoggedIn = isCustomer;
        showAppropriateButtons();
    }

    @FXML
    private void onSignOutButtonClick(ActionEvent event) {
        isManagerLoggedIn = false;
        isCustomerLoggedIn = false;
        showAppropriateButtons();
    }

    @FXML
    private void onCreateNewMovieButtonClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddMovieView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Create New Movie");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    private void displayMovieList() {
        changeArrowButtonVisibility();
        leftMovieImageView.setImage(new Image(
                getClass().getResource(movieList.get(currentMovieIndex).getMoviePicturePath()).toExternalForm()));
        middleMovieImageView.setImage(new Image(
                getClass().getResource(movieList.get(currentMovieIndex + 1).getMoviePicturePath()).toExternalForm()));
        rightMovieImageView.setImage(new Image(
                getClass().getResource(movieList.get(currentMovieIndex + 2).getMoviePicturePath()).toExternalForm()));

        leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
        middleMovieTitleLabel.setText(movieList.get(currentMovieIndex + 1).getTitle());
        rightMovieTitleLabel.setText(movieList.get(currentMovieIndex + 2).getTitle());

        leftMovieShowtimeLabel.setText(movieList.get(currentMovieIndex).getMostRecentScreening());
        middleMovieShowtimeLabel.setText(movieList.get(currentMovieIndex + 1).getMostRecentScreening());
        rightMovieShowtimeLabel.setText(movieList.get(currentMovieIndex + 2).getMostRecentScreening());

    }

    @FXML
    private void onRightMovieArrowButtonClick(ActionEvent event) {
        currentMovieIndex += 1;
        displayMovieList();
    }

    @FXML
    private void onMovieEditButtonClick(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        int movieIndexToEdit = -1;

        if (clickedButton == leftMovieEditButton) {
            movieIndexToEdit = currentMovieIndex;
        } else if (clickedButton == middleMovieEditButton) {
            movieIndexToEdit = currentMovieIndex + 1;
        } else if (clickedButton == rightMovieEditButton) {
            movieIndexToEdit = currentMovieIndex + 2;
        }

        if (movieIndexToEdit != -1 && movieIndexToEdit < movieList.size()) {
            Movie selectedMovie = movieList.get(movieIndexToEdit);
            openEditMovieWindow(selectedMovie);
        }
    }

    private void openEditMovieWindow(Movie movie) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("EditView.fxml"));
            Parent root = loader.load();

            EditViewController editViewController = loader.getController();
            editViewController.setMovie(movie);

            Stage stage = new Stage();
            stage.setTitle("Edit Movie");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLeftMovieArrowButtonClick(ActionEvent event) {
        if (currentMovieIndex == 0) {
            return;
        }
        currentMovieIndex -= 1;
        displayMovieList();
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
            loginViewController.setMainStage((Stage) loginSignupButton.getScene().getWindow());

            Stage stage = new Stage();
            stage.setTitle("Login!");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int getCustomerTypeStatus() {
        if (getIsManagerLoggedIn()) {
            return 1; // Manager
        } else if (getIsCustomerLoggedIn()) {
            return 2; // Customer
        } else {
            return 0; // Not logged in
        }
    }

    private static boolean getIsManagerLoggedIn() {
        return isManagerLoggedIn;
    }

    private static boolean getIsCustomerLoggedIn() {
        return isCustomerLoggedIn;
    }

}
