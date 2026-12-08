package com.example.movieapplication.Model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Represents a screening in the movie application
 * 
 * @author Owen Huxter
 */
public class Screening {

    /**
     * The total number of screenings created
     */
    private static int totalScreenings = 0;
    /**
     * The unique ID of the screening
     */
    private int aScreeningID;
    /**
     * The ID of the movie associated with this screening
     */
    private int aMovieID;
    /**
     * The date of the screening
     */
    private LocalDate aDate;
    /**
     * The time of the screening
     */
    private LocalTime aTime;
    /**
     * The price of the screening
     */
    private BigDecimal aPrice;

    /**
     * Returns the screening room for this screening.
     *
     * @return ScreeningRoom
     */
    private ScreeningRoom aScreeningRoom;

    /**
     * A list of all screenings created
     */
    private final static List<Screening> screeningList = new LinkedList<>();

    /**
     * Constructs a new Screening instance with the specified movie ID, date,
     * time, and price
     *
     * @param pMovieID the ID of the movie
     * @param pDate the date of the screening
     * @param pTime the time of the screening
     * @param pPrice the price of the screening
     */
    public Screening(int pMovieID, String pDate, String pTime, BigDecimal pPrice) {

        this.setMovieID(pMovieID);
        this.setDate(pDate);
        this.setTime(pTime);
        this.setPrice(pPrice);
        this.setScreeningID();
        this.addToScreeningList();
    }

    /**
     * Adds this screening to the list of screenings
     */
    private void addToScreeningList() {
        screeningList.add(this);
    }

    /**
     * Removes screenings that are in the past from the list of screenings
     */
    private static void removeOldScreening() {
        LocalDateTime currentDateTime = LocalDateTime.now();
        screeningList.removeIf(screening -> screening.getDate().isBefore(currentDateTime.toLocalDate())
                || (screening.getDate().isEqual(currentDateTime.toLocalDate())
                        && screening.getTime().isBefore(currentDateTime.toLocalTime())));
    }

    /**
     * Sorts the list of screenings by the earliest screening date and time for
     * each movie, and then by the screening date and time within each movie
     */
    private static void sortMoviesByEarliestScreening() {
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
    private static LocalDateTime getEarliestScreeningDateTime(int pMovieID) {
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
    public static List<Screening> getSortedScreenings() {
        removeOldScreening();
        sortMoviesByEarliestScreening();
        List<Screening> duplicatedScreeningList = new LinkedList<>(screeningList);
        return duplicatedScreeningList;
    }

    /**
     * Sets the ID for a single instace of screening, increments the total
     * number of screenings, and assigns the new ID to the screening instance
     */
    private void setScreeningID() {

        this.aScreeningID = ++totalScreenings;
    }

    /**
     * gets the movie ID for this screening
     * 
     * @return int
     */
    public int getScreeningID() {
        return this.aScreeningID;
    }

    /**
     * sets the movie ID for this screening
     * 
     * @param pMovieID
     */
    private void setMovieID(int pMovieID) {
        if (pMovieID <= 0) {
            throw new IllegalArgumentException("Movie ID must be greater than 0");
        }
        this.aMovieID = pMovieID;
    }

    /**
     * gets the movie ID for this screening
     * 
     * @return int
     */
    public int getMovieID() {
        return this.aMovieID;
    }

    /**
     * sets the date for this screening
     * 
     * @param pDate
     */
    private void setDate(String pDate) {
        if (pDate == null || pDate.isBlank()) {
            throw new IllegalArgumentException("Date cannot be null or empty");
        }
        this.aDate = LocalDate.parse(pDate);
    }

    /**
     * sets the date for this screening
     * 
     * @param pDate
     */
    public void setUpdatedDate(String pDate) {
        setDate(pDate);
    }

    /**
     * gets the date for this screening
     * 
     * @return LocalDate
     */
    public LocalDate getDate() {
        return this.aDate;
    }

    /**
     * sets the time for this screening
     * 
     * @param pTime
     */
    private void setTime(String pTime) {
        if (pTime == null || pTime.isBlank()) {
            throw new IllegalArgumentException("Time cannot be null or empty");
        }
        this.aTime = LocalTime.parse(pTime);
    }

    /**
     * public Setter for updating the time of a screening
     * 
     * @param pTime
     */
    public void setUpdatedTime(String pTime) {
        setTime(pTime);
    }

    /**
     * gets the time for this screening
     * 
     * @return LocalTime
     */
    public LocalTime getTime() {
        return this.aTime;
    }

    /**
     * sets the price for this screening using BigDecimal for floating point
     * precision
     * 
     * @param pPrice
     */
    private void setPrice(BigDecimal pPrice) {
        if (pPrice == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (pPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.aPrice = pPrice;
    }

    /**
     * gets the price for this screening
     * 
     * @return BigDecimal
     */
    public BigDecimal getPrice() {
        return this.aPrice;
    }

    /**
     * gets the total number of screenings created
     * 
     * @return int
     */
    public int getTotalScreenings() {
        return totalScreenings;
    }

    /**
     * Returns a list of screenings for a specific movie ID, sorted by date and
     * time
     *
     * @param pMovieID the ID of the movie
     * @return a list of screenings for the specified movie ID
     */
    public static List<Screening> getScreeningsForMovie(int pMovieID) {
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
     * Sets the screening room for this screening.
     *
     * @param pScreeningRoom the screening room to assign
     */
    public void setScreeningRoom(ScreeningRoom pScreeningRoom) {
        this.aScreeningRoom = pScreeningRoom;
    }

    /**
     * Returns the screening room for this screening.
     *
     * @return ScreeningRoom
     */
    public ScreeningRoom getScreeningRoom() {
        return this.aScreeningRoom;
    }

    public static void removeScreening(Screening pScreening) {
        screeningList.remove(pScreening);
    }

    // 2. Add toString() so ListView<Screening> renders readable text
    @Override
    public String toString() {
        String roomInfo = (aScreeningRoom != null) ? " | " + aScreeningRoom.getScreeningRoomName() : "";
        return aDate + " at " + aTime + roomInfo;
    }

}