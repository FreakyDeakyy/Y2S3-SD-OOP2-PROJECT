package com.example.movieapplication.Model;

import java.util.LinkedList;
import java.util.List;

public class MovieRepository {
    private static final MovieRepository movieRepository = new MovieRepository();

    /**
     * The total number of movies created
     */
    private int totalMovies = 0;

    /**
     * A list of all movies created
     */
    private final List<Movie> movieList = new LinkedList<>();

    private MovieRepository() {
    }

    public static MovieRepository getInstance() {
        return movieRepository;
    }

    int nextMovieID() {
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
     * gets a list of all the movies currently existing in the application, used
     * for showtimes along with the display of main page
     * 
     * @return List<Movie>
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
}
