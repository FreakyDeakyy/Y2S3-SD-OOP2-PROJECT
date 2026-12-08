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

    private void addToScreeningList() {
        screeningList.add(this);
    }

    private static void removeOldScreening() {
        LocalDateTime currentDateTime = LocalDateTime.now();
        screeningList.removeIf(screening -> screening.getDate().isBefore(currentDateTime.toLocalDate())
                || (screening.getDate().isEqual(currentDateTime.toLocalDate())
                        && screening.getTime().isBefore(currentDateTime.toLocalTime())));
    }

    private static void sortMoviesByEarliestScreening() {
        screeningList.sort(
                Comparator.comparing((Screening screening) -> getEarliestScreeningDateTime(screening.getMovieID()))
                        .thenComparing(screening -> LocalDateTime.of(screening.getDate(), screening.getTime())));
    }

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

    public static List<Screening> getSortedScreenings() {
        removeOldScreening();
        sortMoviesByEarliestScreening();
        List<Screening> duplicatedScreeningList = new LinkedList<>(screeningList);
        return duplicatedScreeningList;
    }

    /**
     * Sets the ID for this screening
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

    public void setUpdatedDate(String pDate) {
        if (pDate == null || pDate.isBlank()) {
            throw new IllegalArgumentException("Date cannot be null or empty");
        }
        this.aDate = LocalDate.parse(pDate);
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

    public void setUpdatedTime(String pTime) {
        if (pTime == null || pTime.isBlank()) {
            throw new IllegalArgumentException("Time cannot be null or empty");
        }
        this.aTime = LocalTime.parse(pTime);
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
     * sets the price for this screening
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
     * @return long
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

    // 1. Add field + getter/setter in Screening.java
    private ScreeningRoom aScreeningRoom;

    public void setScreeningRoom(ScreeningRoom pScreeningRoom) {
        this.aScreeningRoom = pScreeningRoom;
    }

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