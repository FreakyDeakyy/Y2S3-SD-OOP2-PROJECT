package com.example.movieapplication.Model;

import java.util.List;

/**
 * Represents a movie in the movie application
 * 
 * @author Owen Huxter
 */
public class Movie {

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
    public Movie(String pTitle, String pGenre, float pDuration, int pMovieID) {
        this.setTitle(pTitle);
        this.setGenre(pGenre);
        this.setDuration(pDuration);
        this.setMovieID(pMovieID);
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
    public void setGenre(String pGenre) {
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
    private void setMovieID(int pMovieID) {
        if (pMovieID <= 0) {
            throw new IllegalArgumentException("Movie ID must be greater than 0");
        }
        this.aMovieID = pMovieID;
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
     * Gets a list of all the screenings for this movie, in the screening class
     * it has a for each loop that checks the movie ID of the screening and
     * compares it to this movie's ID and if they match it adds it to a list and
     * returns that list
     *
     * @param pScreeningRepository the repository containing available
     * screenings
     * @return the screenings associated with this movie
     */
    public List<Screening> getScreenings(ScreeningRepository pScreeningRepository) {
        return pScreeningRepository.getScreeningsForMovie(this.aMovieID);
    }

    /**
     * Sorts the list of screenings got from getScreenings() by time and returns
     * the first one in the list
     * 
     * @return String
     */
    public String getChronologicallyFirstScreening(ScreeningRepository pScreeningRepository) {
        List<Screening> screenings = this.getScreenings(pScreeningRepository);

        if (screenings.isEmpty()) {
            return null;
        }
        return screenings.get(0).getTime().toString();
    }

}
