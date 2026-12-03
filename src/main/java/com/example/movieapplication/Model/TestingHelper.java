package com.example.movieapplication.Model;

/**
 * A helper class for testing the creation of various objects in the movie
 * application. This class provides static methods to create and display
 * information about movies, screenings, tickets, screening rooms, users, and
 * managers.
 * 
 * @author Owen Huxter
 */
public class TestingHelper {
    private static void movieCreationTest() {
        Movie movie1 = new Movie("Inception", "Sci-Fi", 148);
        Movie movie2 = new Movie("The Dark Knight", "Action", 152);
        Movie movie3 = new Movie("Interstellar", "Sci-Fi", 169);
        Movie movie4 = new Movie("The Matrix", "Sci-Fi", 136);

        movie1.setMoviePicturePath("/com/images/interstellar.jpg");
        movie2.setMoviePicturePath("/com/images/lotr.jpg");
        movie3.setMoviePicturePath("/com/images/oppenheimer.jpg");
        movie4.setMoviePicturePath("/com/images/phm.jpg");

        Movie.addMovieToList(movie1);
        Movie.addMovieToList(movie2);
        Movie.addMovieToList(movie3);
        Movie.addMovieToList(movie4);
        System.out.println("Movies created successfully.");

    }

    /**
     * Runs all test methods to create and display information about movies,
     * screenings, tickets, screening rooms, users, and managers.
     */
    public static void testAll() {
        movieCreationTest();
    }
}