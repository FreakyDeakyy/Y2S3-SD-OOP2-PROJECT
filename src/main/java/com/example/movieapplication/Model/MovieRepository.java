package com.example.movieapplication.Model;

import java.util.LinkedList;
import java.util.List;

/**
 * Represents a repository for managing movies in the movie application.
 * Provides methods to add, retrieve, and remove movies, as well as track the
 * total number of movies created.
 * 
 * @author Owen Huxter
 */
public class MovieRepository {

    /**
     * The total number of movies created
     */
    private int totalMovies = 0;

    /**
     * A list of all movies created
     */
    private final List<Movie> movieList = new LinkedList<>();

    public int nextMovieID() {
        return ++totalMovies;
    }

    /**
     * Adds a movie to the list of possible movies to be adding showtimes to
     * 
     * @param pMovie
     */
    public void addMovieToList(Movie pMovie) {
        movieList.add(pMovie);
    }

    /**
     * Creates a new movie with the specified title, genre, and duration, adds
     * it to the list of movies, and returns the created movie.
     *
     * @param pTitle the title of the movie
     * @param pGenre the genre of the movie
     * @param pDuration the duration of the movie in minutes
     * @return the created Movie instance
     */

    public Movie createMovie(String pTitle, String pGenre, float pDuration) {
        Movie movie = new Movie(pTitle, pGenre, pDuration, nextMovieID());
        movieList.add(movie);
        return movie;
    }

    /**
     * Gets a list of all the movies currently existing in the application, used
     * for showtimes along with the display of main page
     *
     * @return the list of movies
     */
    public List<Movie> getMovieList() {
        return movieList;
    }

    /**
     * Gets a movie by its title, used for the edit movie page to get the movie
     * that is being edited
     * 
     * @param pTitle
     * @return Movie
     */
    public Movie getMovieByTitle(String pTitle) {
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
    public void removeMovie(Movie pMovie) {
        movieList.remove(pMovie);
    }

    /**
     * Gets the total number of movies created
     * 
     * @return int
     */
    public int getTotalMovies() {
        return totalMovies;
    }

    /**
     * Clears the movie list and resets the total number of movies to zero.
     * Allows tests to reset the class entirely
     */
    public void clear() {
        movieList.clear();
        totalMovies = 0;
    }
}
