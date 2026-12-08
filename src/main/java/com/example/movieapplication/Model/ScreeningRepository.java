package com.example.movieapplication.Model;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

public class ScreeningRepository {
    private static ScreeningRepository screeningRepository = new ScreeningRepository();

    /**
     * The total number of screenings created
     */
    private int totalScreenings = 0;

    /**
     * A list of all screenings created
     */
    private final List<Screening> screeningList = new LinkedList<>();

    private ScreeningRepository() {
    }

    public static ScreeningRepository getInstance() {
        return screeningRepository;
    }

    int nextScreeningID() {
        return ++totalScreenings;
    }

    public void addScreeningToList(Screening pScreening) {
        screeningList.add(pScreening);
    }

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
    public List<Screening> getSortedScreenings() {
        removeOldScreening();
        sortMoviesByEarliestScreening();
        List<Screening> duplicatedScreeningList = new LinkedList<>(screeningList);
        return duplicatedScreeningList;
    }
}
