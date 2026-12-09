package com.example.movieapplication.Model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a screening in the movie application
 * 
 * @author Owen Huxter
 */
public class Screening {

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
     * Constructs a new Screening instance with the specified movie ID, date,
     * time, and price
     *
     * @param pMovieID the ID of the movie
     * @param pDate the date of the screening
     * @param pTime the time of the screening
     * @param pPrice the price of the screening
     */
    public Screening(int pMovieID, String pDate, String pTime, BigDecimal pPrice, int pScreeningID) {

        this.setMovieID(pMovieID);
        this.setDate(pDate);
        this.setTime(pTime);
        this.setPrice(pPrice);
        this.setScreeningID(pScreeningID);
    }

    /**
     * Copy constructor for creating a snapshot of an existing Screening without
     * incrementing the repository ID counter.
     *
     * @param other The Screening instance to copy
     */
    public Screening(Screening other) {
        if (other == null) {
            throw new IllegalArgumentException("Screening to copy cannot be null");
        }
        this.aScreeningID = other.aScreeningID;
        this.aMovieID = other.aMovieID;
        this.aDate = other.aDate; // LocalDate is immutable
        this.aTime = other.aTime; // LocalTime is immutable
        this.aPrice = other.aPrice; // BigDecimal is immutable
        this.aScreeningRoom = other.aScreeningRoom;
    }

    /**
     * Sets the ID for a single instace of screening, increments the total
     * number of screenings, and assigns the new ID to the screening instance
     */
    private void setScreeningID(int pScreeningID) {
        if (pScreeningID <= 0) {
            throw new IllegalArgumentException("Screening ID must be greater than 0");
        }
        this.aScreeningID = pScreeningID;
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

    /**
     * Returns the string representation of the screening, formatted with its
     * date, time, and assigned screening room (if present).
     *
     * @return String the formatted screening details
     */
    @Override
    public String toString() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");
        String dateTime = String.format("%s at %s",
                this.aDate.format(dateFormatter),
                this.aTime.format(timeFormatter));

        if (this.aScreeningRoom == null) {
            return dateTime;
        }
        return String.format("%s (%s)", dateTime, this.aScreeningRoom);
    }


}