package com.example.movieapplication;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import com.example.movieapplication.Model.CustomerRepository;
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
import javafx.stage.Stage;

/**
 * Controller for the main page view in the movie application. Displays a
 * three-card carousel of movies ordered by their earliest upcoming screening,
 * manages role-based UI controls for guests, customers, and managers, and
 * coordinates navigation to ticket purchasing, authentication, and movie
 * management modals.
 *
 * @author Owen Huxter
 */
public class MainPageViewController {

    /** Button used by unauthenticated users to open the login/sign-up view. */
    @FXML
    private Button loginSignupButton;

    /** Image view displaying the poster for the left movie card. */
    @FXML
    private ImageView leftMovieImageView;

    /** Image view displaying the poster for the center movie card. */
    @FXML
    private ImageView middleMovieImageView;

    /** Image view displaying the poster for the right movie card. */
    @FXML
    private ImageView rightMovieImageView;

    /** Label displaying the title for the left movie card. */
    @FXML
    private Label leftMovieTitleLabel;

    /** Label displaying the title for the center movie card. */
    @FXML
    private Label middleMovieTitleLabel;

    /** Label displaying the title for the right movie card. */
    @FXML
    private Label rightMovieTitleLabel;

    /** Label displaying the earliest showtime for the left movie card. */
    @FXML
    private Label leftMovieShowtimeLabel;

    /** Label displaying the earliest showtime for the center movie card. */
    @FXML
    private Label middleMovieShowtimeLabel;

    /** Label displaying the earliest showtime for the right movie card. */
    @FXML
    private Label rightMovieShowtimeLabel;

    /** Arrow button used to scroll the movie carousel to the left. */
    @FXML
    private Button leftMovieArrowButton;

    /** Button used by authenticated users to log out of the current session. */
    @FXML
    private Button signOutButton;

    /** Arrow button used to scroll the movie carousel to the right. */
    @FXML
    private Button rightMovieArrowButton;

    /** Manager-only button to edit the movie displayed in the left card. */
    @FXML

    private Button leftMovieEditButton;

    /** Manager-only button to open the modal for creating a new movie. */
    @FXML
    private Button createNewMovieButton;

    /** Manager-only button to edit the movie displayed in the center card. */
    @FXML
    private Button middleMovieEditButton;

    /** Manager-only button to edit the movie displayed in the right card. */
    @FXML
    private Button rightMovieEditButton;

    /** Clickable container representing the left movie card. */
    @FXML
    private VBox leftMovieVBox;

    /** Clickable container representing the center movie card. */
    @FXML
    private VBox middleMovieVBox;

    /** Clickable container representing the right movie card. */
    @FXML
    private VBox rightMovieVBox;

    /** Label displaying the genre for the left movie card. */
    @FXML
    private Label leftGenreLabel;

    /** Label displaying the genre for the center movie card. */
    @FXML
    private Label middleGenreLabel;

    /** Label displaying the genre for the right movie card. */
    @FXML
    private Label rightGenreLabel;

    /** Manager-only button to open the movie deletion modal. */
    @FXML
    private Button deleteMovieButton;

    /**
     * Ordered list of {@link Movie} objects currently displayed in the
     * carousel.
     */
    private final List<Movie> movieList = new LinkedList<>();
    private MovieRepository movieRepository = new MovieRepository();
    private ScreeningRepository screeningRepository = new ScreeningRepository();
    private CustomerRepository customerRepository = new CustomerRepository();

    /**
     * Index in {@link #movieList} corresponding to the leftmost visible movie
     * card.
     */
    private int currentMovieIndex = 0;

    /** Flag tracking whether a manager is currently logged in. */
    private boolean isManagerLoggedIn = false;

    /** Flag tracking whether a customer is currently logged in. */
    private boolean isCustomerLoggedIn = false;

    /**
     * Static guard ensuring {@link TestingHelper#testAll(MovieRepository, ScreeningRepository)}
     * runs only on initial page load.
     */
    private static boolean mainPageOpened = false;

    /**
     * Initializes the controller after its root element has been completely
     * processed. Populates initial test data on first launch, loads movies
     * ordered by their earliest screening, configures role-based button
     * visibility, and renders the movie carousel.
     */
    @FXML
    public void initialize() {
        if (!mainPageOpened) {
            mainPageOpened = true;
            TestingHelper.testAll(movieRepository, screeningRepository);
        }
        loadMoviesByEarliestScreening();
        showAppropriateButtons();
        displayMovieList();
    }

    /**
     * Clears and repopulates {@link #movieList} with unique movies ordered
     * chronologically by their earliest scheduled {@link Screening} in
     * {@link ScreeningRepository}.
     */
    private void loadMoviesByEarliestScreening() {
        movieList.clear();
        for (Screening screening : screeningRepository.getSortedScreenings()) {
            for (Movie movie : movieRepository.getMovieList()) {
                if (movie.getMovieID() == screening.getMovieID() && !movieList.contains(movie)) {
                    movieList.add(movie);
                    break;
                }
            }
        }

        int maximumIndex = Math.max(0, movieList.size() - 3);
        if (currentMovieIndex > maximumIndex) {
            currentMovieIndex = maximumIndex;
        }
    }

    /**
     * Opens the Delete Movie modal window ({@code DeleteMovieView.fxml}) and
     * passes a reference to this controller so the movie catalog can be
     * refreshed afterward.
     *
     * @param event The event triggered by clicking the Delete Movie button.
     */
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

    /**
     * Handles mouse clicks on any of the three visible movie cards, resolves
     * the corresponding {@link Movie} from {@link #movieList}, and opens the
     * ticket purchasing window.
     *
     * @param event The {@link MouseEvent} triggered by clicking a movie card
     * {@link VBox}.
     */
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

    /**
     * Loads and displays the ticket purchasing modal
     * ({@code TicketBuyView.fxml}) initialized with the selected {@link Movie}.
     *
     * @param movie The {@link Movie} for which tickets are being purchased.
     */
    private void openBuyTicketMenu(Movie movie) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("TicketBuyView.fxml"));
            Parent root = loader.load();

            TicketBuyController ticketBuyController = loader.getController();
            ticketBuyController.setMainPageController(this);
            ticketBuyController.setMovie(movie);

            Stage stage = new Stage();
            stage.setTitle("Buy Ticket");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading TicketBuyView.fxml: " + e.getMessage());
        }
    }

    /**
     * Updates the visibility of navigation and administrative action buttons
     * based on whether a manager, customer, or unauthenticated guest is
     * currently active.
     */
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

    /**
     * Enables or disables the left and right carousel navigation arrows
     * depending on whether there are additional movies available before or
     * after the visible window.
     */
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

    /**
     * Sets the active user's role flags and refreshes the UI buttons
     * accordingly.
     *
     * @param isManager {@code true} if the active user is a manager.
     * @param isCustomer {@code true} if the active user is a customer.
     */
    public void setCustomerType(boolean isManager, boolean isCustomer) {
        this.isManagerLoggedIn = isManager;
        this.isCustomerLoggedIn = isCustomer;
        showAppropriateButtons();
    }

    /**
     * Logs out the current user by resetting role flags to guest state and
     * updating button visibility.
     *
     */
    @FXML
    public void onSignOutButtonClick() {
        isManagerLoggedIn = false;
        isCustomerLoggedIn = false;
        showAppropriateButtons();
    }

    /**
     * Opens the movie creation modal ({@code EditView.fxml}) in "Create Movie"
     * mode.
     *
     */
    @FXML
    public void onCreateNewMovieButtonClick() {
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

    /**
     * Populates all three movie cards (left, middle, and right) with posters,
     * titles, earliest screening times, and genres when {@link #movieList}
     * contains three or more movies.
     */
    private void movieListMoreThanTwo() {
        leftMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex).getMoviePicturePath()));
        middleMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex + 1).getMoviePicturePath()));
        rightMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex + 2).getMoviePicturePath()));

        leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
        middleMovieTitleLabel.setText(movieList.get(currentMovieIndex + 1).getTitle());
        rightMovieTitleLabel.setText(movieList.get(currentMovieIndex + 2).getTitle());

        leftMovieShowtimeLabel
                .setText(movieList.get(currentMovieIndex).getChronologicallyFirstScreening(screeningRepository));
        middleMovieShowtimeLabel
                .setText(movieList.get(currentMovieIndex + 1).getChronologicallyFirstScreening(screeningRepository));
        rightMovieShowtimeLabel
                .setText(movieList.get(currentMovieIndex + 2).getChronologicallyFirstScreening(screeningRepository));

        leftGenreLabel.setText(movieList.get(currentMovieIndex).getGenre());
        middleGenreLabel.setText(movieList.get(currentMovieIndex + 1).getGenre());
        rightGenreLabel.setText(movieList.get(currentMovieIndex + 2).getGenre());
    }

    /**
     * Reloads movies ordered by their earliest upcoming screening and refreshes
     * the carousel display on the main page.
     */
    public MovieRepository getMovieRepository() {
        return movieRepository;
    }

    public ScreeningRepository getScreeningRepository() {
        return screeningRepository;
    }

    public CustomerRepository getCustomerRepository() {
        return customerRepository;
    }

    public void setRepositories(MovieRepository movieRepository, ScreeningRepository screeningRepository,
            CustomerRepository customerRepository) {
        this.movieRepository = movieRepository;
        this.screeningRepository = screeningRepository;
        this.customerRepository = customerRepository;
        refreshMovieList();
    }

    public void refreshMovieList() {
        loadMoviesByEarliestScreening();
        displayMovieList();
    }

    /**
     * Checks whether {@link #movieList} is empty and clears all poster images
     * and labels across the three movie cards if no movies are available.
     *
     * @return {@code true} if {@link #movieList} is empty; {@code false}
     * otherwise.
     */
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

    /**
     * Updates the navigation arrow states and renders the visible movie cards
     * based on the total number of movies currently in {@link #movieList} (0,
     * 1, 2, or 3+).
     */
    private void displayMovieList() {
        changeArrowButtonVisibility();
        if (listEmpty()) {
            return;
        }
        if (movieList.size() >= 3) {
            movieListMoreThanTwo();
        } else if (movieList.size() == 2) {
            leftGenreLabel.setText(movieList.get(currentMovieIndex).getGenre());
            middleGenreLabel.setText(movieList.get(currentMovieIndex + 1).getGenre());
            rightGenreLabel.setText("");
            leftMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex).getMoviePicturePath()));
            middleMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex + 1).getMoviePicturePath()));
            rightMovieImageView.setImage(null);
            leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
            middleMovieTitleLabel.setText(movieList.get(currentMovieIndex + 1).getTitle());
            rightMovieTitleLabel.setText("");
            leftMovieShowtimeLabel
                    .setText(movieList.get(currentMovieIndex).getChronologicallyFirstScreening(screeningRepository));
            middleMovieShowtimeLabel.setText(
                    movieList.get(currentMovieIndex + 1).getChronologicallyFirstScreening(screeningRepository));
            rightMovieShowtimeLabel.setText("");
        } else if (movieList.size() == 1) {
            leftGenreLabel.setText(movieList.get(currentMovieIndex).getGenre());
            middleGenreLabel.setText("");
            rightGenreLabel.setText("");
            leftMovieImageView.setImage(loadImage(movieList.get(currentMovieIndex).getMoviePicturePath()));
            middleMovieImageView.setImage(null);
            rightMovieImageView.setImage(null);
            leftMovieTitleLabel.setText(movieList.get(currentMovieIndex).getTitle());
            middleMovieTitleLabel.setText("");
            rightMovieTitleLabel.setText("");
            leftMovieShowtimeLabel
                    .setText(movieList.get(currentMovieIndex).getChronologicallyFirstScreening(screeningRepository));
            middleMovieShowtimeLabel.setText("");
            rightMovieShowtimeLabel.setText("");
        }
    }

    /**
     * Advances the movie carousel one position to the right and updates the
     * displayed cards.
     *
     */
    @FXML
    public void onRightMovieArrowButtonClick() {
        currentMovieIndex += 1;
        displayMovieList();
    }

    /**
     * Identifies which movie card's Edit button was clicked and opens the edit
     * modal for the corresponding {@link Movie}.
     *
     * @param event The event triggered by clicking one of the movie Edit
     * buttons.
     */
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

    /**
     * Loads and displays the Edit Movie modal ({@code EditView.fxml})
     * pre-populated with the specified {@link Movie} and current user role
     * context.
     *
     * @param movie The {@link Movie} to edit.
     */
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

    /**
     * Loads an {@link Image} from either an external URI ({@code file:},
     * {@code http:}, {@code https:}) or an internal classpath resource path.
     *
     * @param path The URI string or classpath resource path to the image.
     * @return The loaded {@link Image}, or {@code null} if the path is invalid
     * or not found.
     */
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

    /**
     * Shifts the movie carousel one position to the left (if not already at the
     * start) and updates the displayed cards.
     *
     */
    @FXML
    public void onLeftMovieArrowButtonClick() {
        if (currentMovieIndex == 0) {
            return;
        }
        currentMovieIndex -= 1;
        displayMovieList();
    }

    /**
     * Handles clicks on the Login/Sign-Up button by opening the authentication
     * modal window.
     */
    @FXML
    public void loginSignupButtonClick() {
        System.out.println("Login/Signup button clicked!");
        openLoginWindow();
    }

    /**
     * Loads and displays the Login modal ({@code LoginView.fxml}) and passes
     * the primary application {@link Stage} to {@link LoginViewController}.
     */
    @FXML
    private void openLoginWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("LoginView.fxml"));
            Parent root = loader.load();

            LoginViewController loginViewController = loader.getController();
            loginViewController.setMainStage((Stage) loginSignupButton.getScene().getWindow());
            loginViewController.setMainPageController(this);

            Stage stage = new Stage();
            stage.setTitle("Login");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            System.err.println("Error loading LoginView.fxml: " + e.getMessage());
        }
    }

    /**
     * Returns a numeric status code representing the current user's
     * authentication role.
     *
     * @return {@code 1} if a manager is logged in, {@code 2} if a customer is
     * logged in, or {@code 0} if no user is logged in.
     */
    public int getCustomerTypeStatus() {
        if (getIsManagerLoggedIn()) {
            return 1; // Manager
        } else if (getIsCustomerLoggedIn()) {
            return 2; // Customer
        } else {
            return 0; // Not logged in
        }
    }

    /**
     * Checks whether a manager is currently logged in.
     *
     * @return {@code true} if a manager session is active; {@code false}
     * otherwise.
     */
    private boolean getIsManagerLoggedIn() {
        return isManagerLoggedIn;
    }

    /**
     * Checks whether a customer is currently logged in.
     *
     * @return {@code true} if a customer session is active; {@code false}
     * otherwise.
     */
    private boolean getIsCustomerLoggedIn() {
        return isCustomerLoggedIn;
    }

}
