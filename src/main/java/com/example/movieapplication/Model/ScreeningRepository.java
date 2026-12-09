package com.example.movieapplication.Model;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Represents a repository for managing screenings in the movie application
 * 
 * @author Owen Huxter
 */
public class ScreeningRepository {

    /**
     * The total number of screenings created
     */
    private int totalScreenings = 0;

    /**
     * A list of all screenings created
     */
    private final List<Screening> screeningList = new LinkedList<>();

    /**
     * Returns the next screening ID by incrementing the total number of
     * screenings
     *
     * @return the next screening ID
     */
    public int nextScreeningID() {
        return ++totalScreenings;
    }

    /**
     * Adds a screening to the list of screenings
     *
     * @param pScreening the screening to add
     */
    public void addScreeningToList(Screening pScreening) {
        screeningList.add(pScreening);
    }

    /**
     * Creates a new screening with the specified movie ID, date, time, and
     * price, adds it to the list of screenings, and returns the created
     * screening.
     *
     * @param pMovieID the ID of the movie
     * @param pDate the date of the screening
     * @param pTime the time of the screening
     * @param pPrice the price of the screening
     * @return the created Screening instance
     */
    public Screening createScreening(int pMovieID, String pDate, String pTime, java.math.BigDecimal pPrice) {
        Screening screening = new Screening(pMovieID, pDate, pTime, pPrice, nextScreeningID());
        screeningList.add(screening);
        return screening;
    }

    /**
     * Replaces the screenings for a specific movie with a new list of
     * screenings. Removes any existing screenings for the specified movie ID
     * and adds the new screenings to the list.
     *
     * @param pMovieID the ID of the movie for which screenings are being
     * replaced
     * @param pScreenings the new list of screenings to replace existing
     * screenings
     */
    public void removeScreeningsForMovie(int pMovieID) {
        screeningList.removeIf(screening -> screening.getMovieID() == pMovieID);
    }

    /**
     * Replaces the screenings for a specific movie with a new list of
     * screenings. Removes any existing screenings for the specified movie ID
     * and adds the new screenings to the list.
     *
     * @param pMovieID the ID of the movie for which screenings are being
     * replaced
     * @param pScreenings the new list of screenings to replace existing
     * screenings
     */
    public void replaceScreeningsForMovie(int pMovieID, List<Screening> pScreenings) {
        for (Screening screening : pScreenings) {
            if (screening == null || screening.getMovieID() != pMovieID) {
                throw new IllegalArgumentException("All screenings must belong to the specified movie");
            }
        }

        screeningList.removeIf(screening -> screening.getMovieID() == pMovieID);
        for (Screening screening : pScreenings) {
            if (!screeningList.contains(screening)) {
                screeningList.add(screening);
            }
        }
    }

    /**
     * Returns a list of screenings for a specific movie, sorted by date and
     * time.
     *
     * @param pMovieID the ID of the movie for which screenings are being
     * retrieved
     * @return a list of screenings for the specified movie, sorted by date and
     * time
     */
    public List<Screening> getScreeningsForMovie(int pMovieID) {
        List<Screening> screenings = new LinkedList<>();
        for (Screening screening : screeningList) {
            if (screening.getMovieID() == pMovieID) {
                screenings.add(screening);
            }
        }
        screenings.sort(Comparator.comparing(screening -> LocalDateTime.of(screening.getDate(), screening.getTime())));
        return screenings;
    }

    /**
     * Removes screenings that are in the past from the list of screenings
     */
    private void removeOldScreening() {
        LocalDateTime currentDateTime = LocalDateTime.now();
        screeningList.removeIf(screening -> screening.getDate().isBefore(currentDateTime.toLocalDate())
                || (screening.getDate().isEqual(currentDateTime.toLocalDate())
                        && screening.getTime().isBefore(currentDateTime.toLocalTime())));
    }

    /**
     * Sorts the list of screenings by the earliest screening date and time for
     * each movie, and then by the screening date and time within each movie
     */
    private void sortMoviesByEarliestScreening() {
        screeningList.sort(
                Comparator.comparing((Screening screening) -> getEarliestScreeningDateTime(screening.getMovieID()))
                        .thenComparing(screening -> LocalDateTime.of(screening.getDate(), screening.getTime())));
    }

    /**
     * Gets the earliest screening date and time for a given movie ID
     *
     * @param pMovieID the ID of the movie
     * @return the earliest screening date and time, or null if no screenings
     * exist for the movie
     */
    private LocalDateTime getEarliestScreeningDateTime(int pMovieID) {
        LocalDateTime earliestDateTime = null;
        for (Screening screening : screeningList) {
            if (screening.getMovieID() == pMovieID) {
                LocalDateTime dateTime = LocalDateTime.of(screening.getDate(), screening.getTime());
                if (earliestDateTime == null || dateTime.isBefore(earliestDateTime)) {
                    earliestDateTime = dateTime;
                }
            }
        }
        return earliestDateTime;
    }

    /**
     * Returns a sorted list of screenings, removing old screenings and sorting
     * by the earliest screening date and time for each movie
     *
     * @return a list of sorted screenings
     */
    public void clear() {
        screeningList.clear();
        totalScreenings = 0;
    }

    /**
     * Returns a sorted list of screenings, removing old screenings and sorting
     * by the earliest screening date and time for each movie
     *
     * @return a list of sorted screenings
     */
    public List<Screening> getSortedScreenings() {
        removeOldScreening();
        sortMoviesByEarliestScreening();
        return new LinkedList<>(screeningList);
    }
}
