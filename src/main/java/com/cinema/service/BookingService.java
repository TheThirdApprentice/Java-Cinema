package com.cinema.service;

import com.cinema.dao.BookingDAO;
import com.cinema.dao.ShowtimeDAO;
import com.cinema.models.Booking;
import com.cinema.models.Showtime;

import java.util.List;

public class BookingService {

    private final BookingDAO bookingDAO;
    private final ShowtimeDAO showtimeDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAO();
        this.showtimeDAO = new ShowtimeDAO();
    }

    /**
     * Get all bookings
     */
    public List<Booking> getAllBookings() {
        return bookingDAO.getAllBookings();
    }

    /**
     * Get a specific booking by ID
     */
    public Booking getBookingById(int bookingId) {
        return bookingDAO.getBookingById(bookingId);
    }

    /**
     * Create a new booking with validation and seat management
     */
    public boolean createBooking(int showtimeId, String customerName, String customerEmail,
                                 String customerPhone, int seatsBooked,
                                 StringBuilder errorMessage) {

        // Validation
        if (!validateBookingData(customerName, seatsBooked, errorMessage)) {
            return false;
        }

        // Check if showtime exists
        Showtime showtime = showtimeDAO.getShowtimeById(showtimeId);
        if (showtime == null) {
            errorMessage.append("Showtime not found");
            return false;
        }

        // Check seat availability
        int availableSeats = showtimeDAO.getAvailableSeats(showtimeId);
        if (availableSeats < seatsBooked) {
            errorMessage.append("Not enough seats available! Only " + availableSeats + " seats left.");
            return false;
        }

        // Calculate total price
        double totalPrice = showtime.getPrice() * seatsBooked;

        // Create booking object
        Booking booking = new Booking(0, showtimeId, showtime.getMovieTitle(), "",
                customerName, customerEmail, customerPhone,
                seatsBooked, totalPrice, null);

        // Save booking
        boolean success = bookingDAO.addBooking(booking);

        if (success) {
            // Update available seats (decrease)
            showtimeDAO.updateAvailableSeats(showtimeId, -seatsBooked);
        } else {
            errorMessage.append("Failed to create booking in database");
        }

        return success;
    }

    /**
     * Update an existing booking with validation and seat management
     */
    public boolean updateBooking(int bookingId, int showtimeId, String customerName,
                                 String customerEmail, String customerPhone,
                                 int newSeatsBooked, int oldSeatsBooked,
                                 StringBuilder errorMessage) {

        // Validation
        if (!validateBookingData(customerName, newSeatsBooked, errorMessage)) {
            return false;
        }

        // Check if showtime exists
        Showtime showtime = showtimeDAO.getShowtimeById(showtimeId);
        if (showtime == null) {
            errorMessage.append("Showtime not found");
            return false;
        }

        // Calculate seat difference
        int seatDifference = newSeatsBooked - oldSeatsBooked;

        // If increasing seats, check availability
        if (seatDifference > 0) {
            int availableSeats = showtimeDAO.getAvailableSeats(showtimeId);
            if (availableSeats < seatDifference) {
                errorMessage.append("Not enough seats available! Only " + availableSeats + " additional seats available.");
                return false;
            }
        }

        // Calculate total price
        double totalPrice = showtime.getPrice() * newSeatsBooked;

        // Create booking object
        Booking booking = new Booking(bookingId, showtimeId, showtime.getMovieTitle(), "",
                customerName, customerEmail, customerPhone,
                newSeatsBooked, totalPrice, null);

        // Update booking
        boolean success = bookingDAO.updateBooking(booking);

        if (success) {
            // Update available seats (decrease if more seats, increase if fewer seats)
            showtimeDAO.updateAvailableSeats(showtimeId, -seatDifference);
        } else {
            errorMessage.append("Failed to update booking in database");
        }

        return success;
    }

    /**
     * Cancel a booking (delete) and restore seats
     */
    public boolean cancelBooking(int bookingId, StringBuilder errorMessage) {
        if (bookingId <= 0) {
            errorMessage.append("Invalid booking ID");
            return false;
        }

        // Get booking details to restore seats
        Booking booking = bookingDAO.getBookingById(bookingId);
        if (booking == null) {
            errorMessage.append("Booking not found");
            return false;
        }

        // Delete booking
        boolean success = bookingDAO.deleteBooking(bookingId);

        if (success) {
            // Restore seats
            showtimeDAO.updateAvailableSeats(booking.getShowtimeId(), booking.getSeatsBooked());
        } else {
            errorMessage.append("Failed to cancel booking");
        }

        return success;
    }

    /**
     * Calculate total price for a booking
     */
    public double calculateTotalPrice(int showtimeId, int seatsBooked) {
        Showtime showtime = showtimeDAO.getShowtimeById(showtimeId);
        if (showtime == null) {
            return 0.0;
        }
        return showtime.getPrice() * seatsBooked;
    }

    /**
     * Validate booking data
     */
    private boolean validateBookingData(String customerName, int seatsBooked,
                                        StringBuilder errorMessage) {

        if (customerName == null || customerName.trim().isEmpty()) {
            errorMessage.append("Customer name is required");
            return false;
        }

        if (customerName.length() > 100) {
            errorMessage.append("Customer name must be less than 100 characters");
            return false;
        }

        if (seatsBooked <= 0) {
            errorMessage.append("Number of seats must be positive");
            return false;
        }

        if (seatsBooked > 20) {
            errorMessage.append("Cannot book more than 20 seats at once");
            return false;
        }

        return true;
    }
}