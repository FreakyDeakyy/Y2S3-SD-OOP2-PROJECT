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

    /**
     * Creates and displays information about movies and screenings for testing
     * purposes. This method creates several movies, sets their picture paths,
     * and creates screenings for each movie with specified dates, times, and
     * prices.
     *
     * @param pMovieRepository the MovieRepository instance to use for creating
     * movies
     * @param pScreeningRepository the ScreeningRepository instance to use for
     * creating screenings
     */
    private static void movieCreationTest(MovieRepository pMovieRepository, ScreeningRepository pScreeningRepository) {
        Movie movie1 = pMovieRepository.createMovie("Interstellar", "Sci-Fi", 148);
        Movie movie2 = pMovieRepository.createMovie("The Lord of the Rings", "Action", 152);
        Movie movie3 = pMovieRepository.createMovie("Oppenheimer", "Sci-Fi", 169);
        Movie movie4 = pMovieRepository.createMovie("Project Hail Mary", "Sci-Fi", 136);

        movie1.setMoviePicturePath("/com/images/interstellar.jpg");
        movie2.setMoviePicturePath("/com/images/lotr.jpg");
        movie3.setMoviePicturePath("/com/images/oppenheimer.jpg");
        movie4.setMoviePicturePath("/com/images/phm.jpg");

        pScreeningRepository.createScreening(movie1.getMovieID(), "2026-12-09", "19:00", BigDecimal.valueOf(15.00));
        pScreeningRepository.createScreening(movie1.getMovieID(), "2026-12-09", "21:30", BigDecimal.valueOf(15.00));
        pScreeningRepository.createScreening(movie2.getMovieID(), "2026-12-09", "20:00", BigDecimal.valueOf(17.00));
        pScreeningRepository.createScreening(movie3.getMovieID(), "2026-12-09", "18:30", BigDecimal.valueOf(16.00));
        pScreeningRepository.createScreening(movie4.getMovieID(), "2026-12-09", "22:00", BigDecimal.valueOf(14.00));

        System.out.println("Movies created successfully.");

    }

    /**
     * Runs all test methods to create and display information about movies,
     * screenings, tickets, screening rooms, users, and managers.
     */
    public static void testAll(MovieRepository pMovieRepository, ScreeningRepository pScreeningRepository) {
        movieCreationTest(pMovieRepository, pScreeningRepository);
    }
}