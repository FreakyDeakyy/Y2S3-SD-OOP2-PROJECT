package com.example.movieapplication;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import com.example.movieapplication.Model.Movie;
import com.example.movieapplication.Model.MovieRepository;
import com.example.movieapplication.Model.Screening;
import com.example.movieapplication.Model.ScreeningRepository;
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
import javafx.stage.Modality;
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
    private Button signOutButton;

    @FXML
    private Button rightMovieArrowButton;

    @FXML

    private Button leftMovieEditButton;

    @FXML
    private Button createNewMovieButton;

    @FXML
    private Button middleMovieEditButton;

    @FXML
    private Button rightMovieEditButton;

    @FXML
    private VBox leftMovieVBox;

    @FXML
    private VBox middleMovieVBox;

    @FXML
    private VBox rightMovieVBox;

    @FXML
    private Label leftGenreLabel;

    @FXML
    private Label middleGenreLabel;

    @FXML
    private Label rightGenreLabel;

    @FXML
    private Button deleteMovieButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label rightGenereLabel;

    @FXML
    private Label middleGenereLabel;

    @FXML
    private Label leftGenereLabel;
    private final List<Movie> movieList = new LinkedList<>();

    private int currentMovieIndex = 0;

    private boolean isManagerLoggedIn = false; // Track if a manager is
                                               // logged
    // in

    private boolean isCustomerLoggedIn = false; // Track if a customer is
                                                // logged
    // in

    private static boolean mainPageOpened = false;

    @FXML
    public void initialize() {
        if (!mainPageOpened) {
            mainPageOpened = true;
            TestingHelper.testAll();
        }
        loadMoviesByEarliestScreening();
        showAppropriateButtons();
        displayMovieList();
    }

    private void loadMoviesByEarliestScreening() {
        movieList.clear();
        for (Screening screening : ScreeningRepository.getInstance().getSortedScreenings()) {
            for (Movie movie : MovieRepository.getInstance().getMovieList()) {
                if (movie.getMovieID() == screening.getMovieID() && !movieList.contains(movie)) {
                    movieList.add(movie);
                    break;
                }
            }
        }
    }

    @FXML
    public void onDeleteMovieButtonClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DeleteMovieView.fxml"));
            Parent root = loader.load();

            DeleteMovieController deleteMovieController = loader.getController();
            deleteMovieController.setMainPageController(this);

            Stage stage = new Stage();
            stage.setTitle("Delete Movie");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading DeleteMovieView.fxml: " + e.getMessage());
        }
    }

    @FXML
    public void onMovieCardClick(MouseEvent event) {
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
            openBuyTicketMenu(selectedMovie);
        }
    }

    private void openBuyTicketMenu(Movie movie) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("TicketBuyView.fxml"));
            Parent root = loader.load();

            TicketBuyController ticketBuyController = loader.getController();
            ticketBuyController.setMovie(movie);
            ticketBuyController.setMainPageController(this);

            Stage stage = new Stage();
            stage.setTitle("Buy Ticket");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading TicketBuyView.fxml: " + e.getMessage());
        }
    }

    private void showAppropriateButtons() {
        if (isManagerLoggedIn) {
            loginSignupButton.setVisible(false);
            signOutButton.setVisible(true);
            createNewMovieButton.setVisible(true);
            leftMovieEditButton.setVisible(true);
            middleMovieEditButton.setVisible(true);
            rightMovieEditButton.setVisible(true);
            deleteMovieButton.setVisible(true);
        } else if (isCustomerLoggedIn) {
            loginSignupButton.setVisible(false);
            signOutButton.setVisible(true);
            createNewMovieButton.setVisible(false);
            deleteMovieButton.setVisible(false);
            leftMovieEditButton.setVisible(false);
            middleMovieEditButton.setVisible(false);
            rightMovieEditButton.setVisible(false);
        } else {
            loginSignupButton.setVisible(true);
            signOutButton.setVisible(false);
            createNewMovieButton.setVisible(false);
            leftMovieEditButton.setVisible(false);
            middleMovieEditButton.setVisible(false);
            rightMovieEditButton.setVisible(false);
            deleteMovieButton.setVisible(false);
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
    public void onSignOutButtonClick(ActionEvent event) {
        isManagerLoggedIn = false;
        isCustomerLoggedIn = false;
        showAppropriateButtons();
    }

    @FXML
    public void onCreateNewMovieButtonClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("EditView.fxml"));
            Parent root = loader.load();
            EditViewController editViewController = loader.getController();
            editViewController.setMovie(null, this, this.isManagerLoggedIn, this.isCustomerLoggedIn);
            editViewController.setCustomText("Create Movie");

            Stage stage = new Stage();
            stage.setTitle("Create New Movie");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading EditView.fxml: " + e.getMessage());
        }

    }

    private void movieListMoreThanTwo() {
        leftMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex).getMoviePicturePath()));
        middleMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex + 1).getMoviePicturePath()));
        rightMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex + 2).getMoviePicturePath()));

        leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
        middleMovieTitleLabel.setText(movieList.get(currentMovieIndex + 1).getTitle());
        rightMovieTitleLabel.setText(movieList.get(currentMovieIndex + 2).getTitle());

        leftMovieShowtimeLabel.setText(movieList.get(currentMovieIndex).getChronologicallyFirstScreening());
        middleMovieShowtimeLabel.setText(movieList.get(currentMovieIndex + 1).getChronologicallyFirstScreening());
        rightMovieShowtimeLabel.setText(movieList.get(currentMovieIndex + 2).getChronologicallyFirstScreening());

        leftGenreLabel.setText(movieList.get(currentMovieIndex).getGenre());
        middleGenreLabel.setText(movieList.get(currentMovieIndex + 1).getGenre());
        rightGenreLabel.setText(movieList.get(currentMovieIndex + 2).getGenre());
    }

    public void refreshMovieList() {
        loadMoviesByEarliestScreening();
        displayMovieList();
    }

    private boolean listEmpty() {
        if (movieList.isEmpty()) {
            leftMovieImageView.setImage(null);
            middleMovieImageView.setImage(null);
            rightMovieImageView.setImage(null);

            leftMovieTitleLabel.setText("");
            middleMovieTitleLabel.setText("");
            rightMovieTitleLabel.setText("");

            leftMovieShowtimeLabel.setText("");
            middleMovieShowtimeLabel.setText("");
            rightMovieShowtimeLabel.setText("");

            leftGenreLabel.setText("");
            middleGenreLabel.setText("");
            rightGenreLabel.setText("");

            return true;
        }
        return false;
    }

    private void displayMovieList() {
        changeArrowButtonVisibility();
        if (listEmpty()) {
            return;
        }
        if (movieList.size() >= 3) {
            movieListMoreThanTwo();
        } else if (movieList.size() == 2) {
            rightGenereLabel.setText("");
            leftMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex).getMoviePicturePath()));
            middleMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex + 1).getMoviePicturePath()));
            rightMovieImageView.setImage(null);
            leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
            middleMovieTitleLabel.setText(movieList.get(currentMovieIndex + 1).getTitle());
            rightMovieTitleLabel.setText("");
            leftMovieShowtimeLabel.setText(movieList.get(currentMovieIndex).getChronologicallyFirstScreening());
            middleMovieShowtimeLabel.setText(movieList.get(currentMovieIndex + 1).getChronologicallyFirstScreening());
            rightMovieShowtimeLabel.setText("");
        } else if (movieList.size() == 1) {
            rightGenereLabel.setText("");
            middleGenereLabel.setText("");
            leftMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex).getMoviePicturePath()));
            middleMovieImageView.setImage(null);
            rightMovieImageView.setImage(null);
            leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
            middleMovieTitleLabel.setText("");
            rightMovieTitleLabel.setText("");
            leftMovieShowtimeLabel.setText(movieList.get(currentMovieIndex).getChronologicallyFirstScreening());
            middleMovieShowtimeLabel.setText("");
            rightMovieShowtimeLabel.setText("");
        }
    }

    @FXML
    public void onRightMovieArrowButtonClick(ActionEvent event) {
        currentMovieIndex += 1;
        displayMovieList();
    }

    @FXML
    public void onMovieEditButtonClick(ActionEvent event) {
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
            FXMLLoader fxmlLoader = new FXMLLoader(MovieApplication.class.getResource("EditView.fxml"));
            Parent root = fxmlLoader.load();

            EditViewController editController = fxmlLoader.getController();
            editController.setMovie(movie, this, this.isManagerLoggedIn, this.isCustomerLoggedIn);

            Stage stage = new Stage();
            stage.setTitle("Edit Movie");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading EditView.fxml: " + e.getMessage());
        }
    }

    private Image loadImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        if (path.startsWith("file:") || path.startsWith("http:") || path.startsWith("https:")) {
            return new Image(path);
        }
        java.net.URL resourceUrl = getClass().getResource(path);
        return (resourceUrl != null) ? new Image(resourceUrl.toExternalForm()) : null;
    }

    @FXML
    public void onLeftMovieArrowButtonClick(ActionEvent event) {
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
            stage.setTitle("Login");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();
        } catch (IOException e) {
            System.err.println("Error loading LoginView.fxml: " + e.getMessage());
        }
    }

    public int getCustomerTypeStatus() {
        if (getIsManagerLoggedIn()) {
            return 1; // Manager
        } else if (getIsCustomerLoggedIn()) {
            return 2; // Customer
        } else {
            return 0; // Not logged in
        }
    }

    private boolean getIsManagerLoggedIn() {
        return isManagerLoggedIn;
    }

    private boolean getIsCustomerLoggedIn() {
        return isCustomerLoggedIn;
    }

}
