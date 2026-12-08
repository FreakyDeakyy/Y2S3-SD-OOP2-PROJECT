package com.example.movieapplication.Model;

import java.math.BigDecimal;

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
        Movie movie1 = new Movie("Interstellar", "Sci-Fi", 148);
        Movie movie2 = new Movie("The Lord of the Rings", "Action", 152);
        Movie movie3 = new Movie("Oppenheimer", "Sci-Fi", 169);
        Movie movie4 = new Movie("Project Hail Mary", "Sci-Fi", 136);

        movie1.setMoviePicturePath("/com/images/interstellar.jpg");
        movie2.setMoviePicturePath("/com/images/lotr.jpg");
        movie3.setMoviePicturePath("/com/images/oppenheimer.jpg");
        movie4.setMoviePicturePath("/com/images/phm.jpg");

        Movie.addMovieToList(movie1);
        Movie.addMovieToList(movie2);
        Movie.addMovieToList(movie3);
        Movie.addMovieToList(movie4);

        new Screening(movie1.getMovieID(), "2026-12-08", "19:00", BigDecimal.valueOf(15.00));
        new Screening(movie1.getMovieID(), "2026-12-08", "21:30", BigDecimal.valueOf(15.00));
        new Screening(movie2.getMovieID(), "2026-12-08", "20:00", BigDecimal.valueOf(17.00));
        new Screening(movie3.getMovieID(), "2026-12-08", "18:30", BigDecimal.valueOf(16.00));
        new Screening(movie4.getMovieID(), "2026-12-08", "22:00", BigDecimal.valueOf(14.00));

        movie1.setSubtitle("Mankind was born on Earth. It was never meant to die here.");
        movie2.setSubtitle("One ring to rule them all.");
        movie3.setSubtitle("The world forever changes.");
        movie4.setSubtitle("An extinction-level threat. A lone astronaut.");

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