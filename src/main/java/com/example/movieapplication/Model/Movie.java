package com.example.movieapplication.Model;

import javafx.collections.ObservableList;

import java.util.LinkedList;
import java.util.List;

/**
 * Represents a movie in the movie application
 * 
 * @author Owen Huxter
 */
public class Movie {

    /**
     * The total number of movies created
     */
    private static int totalMovies = 0;
    /**
     * The unique ID of the movie
     */
    private int aMovieID;
    /**
     * The title of the movie
     */
    private String aTitle;
    /**
     * The movie's subtitles
     */
    private String aSubtitle;
    /**
     * The genre of the movie
     */
    private String aGenre;
    /**
     * The duration of the movie in minutes
     */
    private float aDuration;

    /**
     * A list of all movies created
     */
    private final static List<Movie> movieList = new LinkedList<>();

    /**
     * The path to the movie's picture
     */
    private String aMoviePicturePath;

    /**
     * Constructs a new Movie instance with the specified title, genre, and
     * duration
     *
     * @param pTitle the title of the movie
     * @param pGenre the genre of the movie
     * @param pDuration the duration of the movie in minutes
     */
    public Movie(String pTitle, String pGenre, float pDuration) {
        this.setTitle(pTitle);
        this.setGenre(pGenre);
        this.setDuration(pDuration);
        this.setMovieID();
    }

    /**
     * Sets the title of the movie
     * 
     * @param pTitle the title to set
     */
    private void setTitle(String pTitle) {
        if (pTitle == null || pTitle.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.aTitle = pTitle;
    }

    /**
     * @param pTitle
     */
    public void setUpdatedTitle(String pTitle) {
        if (pTitle == null || pTitle.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.aTitle = pTitle;
    }

    /**
     * Sets the subtitles of the movie
     * 
     * @param pSubtitle the subtitles to set
     */
    public void setSubtitle(String pSubtitle) {
        if (pSubtitle == null || pSubtitle.isBlank()) {
            throw new IllegalArgumentException("Subtitles cannot be null or empty");
        }
        this.aSubtitle = pSubtitle;
    }

    /**
     * Gets the Title of The Movie
     * 
     * @return String
     */
    public String getTitle() {
        return this.aTitle;
    }

    /**
     * Gets the Subtitles of The Movie
     * 
     * @return String
     */
    public String getSubtitle() {
        return this.aSubtitle;
    }

    /**
     * Sets the genre of the movie
     * 
     * @param pGenre
     */
    private void setGenre(String pGenre) {
        if (pGenre == null || pGenre.isBlank()) {
            throw new IllegalArgumentException("Genre cannot be null or empty");
        }
        this.aGenre = pGenre;
    }

    /**
     * Gets the Genre of The Movie
     * 
     * @return String
     */
    public String getGenre() {
        return this.aGenre;
    }

    /**
     * Sets the duration of the movie in minutes
     * 
     * @param pDuration
     */
    private void setDuration(float pDuration) {
        if (pDuration <= 0) {
            throw new IllegalArgumentException("Duration must be greater than 0");
        }
        this.aDuration = pDuration;
    }

    /**
     * Gets the Duration of The Movie
     * 
     * @return float
     */
    public float getDuration() {
        return this.aDuration;
    }

    /**
     * Sets the ID for this movie by incrementing it
     */
    private void setMovieID() {

        this.aMovieID = ++totalMovies;
    }

    /**
     * gets the ID for this movie
     * 
     * @return int
     */
    public int getMovieID() {
        return this.aMovieID;
    }

    /**
     * Gets the total number of movies created
     * 
     * @return int
     */
    public static int getTotalMovies() {
        return totalMovies;
    }

    /**
     * Adds a movie to the list of possible movies to be adding showtimes to
     * 
     * @param pMovie
     */
    public static void addMovieToList(Movie pMovie) {
        movieList.add(pMovie);
    }

    /**
     * sets the pictures path so when editing it can be changed
     * 
     * @param pMoviePicturePath
     * @return String
     */
    public String setMoviePicturePath(String pMoviePicturePath) {
        this.aMoviePicturePath = pMoviePicturePath;
        return this.aMoviePicturePath;
    }

    /**
     * Gets the pictures path so the the places that need it for the movie can
     * access it
     * 
     * @return String
     */
    public String getMoviePicturePath() {
        return this.aMoviePicturePath;
    }

    /**
     * gets a list of all the movies currently existing in the application, used
     * for showtimes along with the display of main page
     * 
     * @return List<Movie>
     */
    public static List<Movie> getMovieList() {
        return movieList;
    }

    /**
     * Gets a list of all the screenings for this movie, in the screening class
     * it has a for each loop that checks the movie ID of the screening and
     * compares it to this movie's ID and if they match it adds it to a list and
     * returns that list
     * 
     * @return List<Screening>
     */
    public List<Screening> getScreenings() {
        return Screening.getScreeningsForMovie(this.aMovieID);
    }

    /**
     * Sorts the list of screenings got from getScreenings() by time and returns
     * the first one in the list
     * 
     * @return String
     */
    public String getChronologicallyFirstScreening() {
        List<Screening> screenings = this.getScreenings();

        if (screenings.isEmpty()) {
            return null;
        }
        return screenings.get(0).getTime().toString();
    }

    /**
     * Gets a movie by its title, used for the edit movie page to get the movie
     * that is being edited
     * 
     * @param pTitle
     * @return Movie
     */
    public static Movie getMovieByTitle(String pTitle) {
        for (Movie movie : movieList) {
            if (movie.getTitle().equalsIgnoreCase(pTitle)) {
                return movie;
            }
        }
        return null;
    }

    /**
     * Removes a movie from the list of possible movies from the delete menu,
     * used for the delete movie page to remove a movie from the list of
     * possible movies.
     * 
     * @param pMovie
     */
    public static void removeMovie(Movie pMovie) {
        movieList.remove(pMovie);
        totalMovies--;
    }

    public void setScreenings(ObservableList<Screening> showTimeList) {
        for (Screening existing : this.getScreenings()) {
            if (!showTimeList.contains(existing)) {
                Screening.removeScreening(existing);
            }
        }
    }

}
