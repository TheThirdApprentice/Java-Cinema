package com.cinema.service;

import com.cinema.dao.ShowtimeDAO;
import com.cinema.dao.MovieDAO;
import com.cinema.models.Showtime;
import com.cinema.models.Movie;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ShowtimeService {

    private final ShowtimeDAO showtimeDAO;
    private final MovieDAO movieDAO;

    public ShowtimeService() {
        this.showtimeDAO = new ShowtimeDAO();
        this.movieDAO = new MovieDAO();
    }

    /**
     * Get all showtimes
     */
    public List<Showtime> getAllShowtimes() {
        return showtimeDAO.getAllShowtimes();
    }

    /**
     * Get only upcoming showtimes (today and future)
     */
    public List<Showtime> getUpcomingShowtimes() {
        return showtimeDAO.getUpcomingShowtimes();
    }

    /**
     * Get a specific showtime by ID
     */
    public Showtime getShowtimeById(int showtimeId) {
        return showtimeDAO.getShowtimeById(showtimeId);
    }

    /**
     * Add a new showtime with validation
     */
    public boolean addShowtime(int movieId, int screenNumber, LocalDate showDate,
                               LocalTime showTime, double price, int availableSeats,
                               StringBuilder errorMessage) {

        // Validation
        if (!validateShowtimeData(movieId, screenNumber, showDate, showTime, price,
                availableSeats, errorMessage)) {
            return false;
        }

        // Check if movie exists
        Movie movie = movieDAO.getMovieById(movieId);
        if (movie == null) {
            errorMessage.append("Movie not found");
            return false;
        }

        // Create showtime object
        Showtime showtime = new Showtime(0, movieId, movie.getTitle(), screenNumber,
                showDate, showTime, price, availableSeats);

        // Save to database
        boolean success = showtimeDAO.addShowtime(showtime);

        if (!success) {
            errorMessage.append("Failed to add showtime to database");
        }

        return success;
    }

    /**
     * Update an existing showtime with validation
     */
    public boolean updateShowtime(int showtimeId, int movieId, int screenNumber,
                                  LocalDate showDate, LocalTime showTime, double price,
                                  int availableSeats, StringBuilder errorMessage) {

        // Validation
        if (!validateShowtimeData(movieId, screenNumber, showDate, showTime, price,
                availableSeats, errorMessage)) {
            return false;
        }

        // Check if movie exists
        Movie movie = movieDAO.getMovieById(movieId);
        if (movie == null) {
            errorMessage.append("Movie not found");
            return false;
        }

        // Create showtime object
        Showtime showtime = new Showtime(showtimeId, movieId, movie.getTitle(),
                screenNumber, showDate, showTime, price, availableSeats);

        // Update in database
        boolean success = showtimeDAO.updateShowtime(showtime);

        if (!success) {
            errorMessage.append("Failed to update showtime in database");
        }

        return success;
    }

    /**
     * Delete a showtime
     */
    public boolean deleteShowtime(int showtimeId, StringBuilder errorMessage) {
        if (showtimeId <= 0) {
            errorMessage.append("Invalid showtime ID");
            return false;
        }

        boolean success = showtimeDAO.deleteShowtime(showtimeId);

        if (!success) {
            errorMessage.append("Failed to delete showtime. It may have associated bookings.");
        }

        return success;
    }

    /**
     * Get available seats for a showtime
     */
    public int getAvailableSeats(int showtimeId) {
        return showtimeDAO.getAvailableSeats(showtimeId);
    }

    /**
     * Update available seats (used by booking service)
     */
    public boolean updateAvailableSeats(int showtimeId, int seatsChange) {
        return showtimeDAO.updateAvailableSeats(showtimeId, seatsChange);
    }

    /**
     * Validate showtime data
     */
    private boolean validateShowtimeData(int movieId, int screenNumber, LocalDate showDate,
                                         LocalTime showTime, double price, int availableSeats,
                                         StringBuilder errorMessage) {

        if (movieId <= 0) {
            errorMessage.append("Invalid movie ID");
            return false;
        }

        if (screenNumber <= 0) {
            errorMessage.append("Screen number must be positive");
            return false;
        }

        if (screenNumber > 20) {
            errorMessage.append("Screen number seems unrealistic (max 20)");
            return false;
        }

        if (showDate == null) {
            errorMessage.append("Show date is required");
            return false;
        }

        if (showDate.isBefore(LocalDate.now())) {
            errorMessage.append("Show date cannot be in the past");
            return false;
        }

        if (showTime == null) {
            errorMessage.append("Show time is required");
            return false;
        }

        if (price <= 0) {
            errorMessage.append("Price must be positive");
            return false;
        }

        if (price > 1000) {
            errorMessage.append("Price seems unrealistic (max 1000)");
            return false;
        }

        if (availableSeats < 0) {
            errorMessage.append("Available seats cannot be negative");
            return false;
        }

        if (availableSeats > 500) {
            errorMessage.append("Available seats seems unrealistic (max 500)");
            return false;
        }

        return true;
    }
}