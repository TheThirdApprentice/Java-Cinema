package com.cinema.dao;

import com.cinema.database.DatabaseConnection;
import com.cinema.models.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public Booking book(ResultSet resultSet) throws SQLException {
        String showDateTime = resultSet.getDate("show_date") + " " +
                resultSet.getTime("show_time");
        return new Booking(
                resultSet.getInt("booking_id"),
                resultSet.getInt("showtime_id"),
                resultSet.getString("title"),
                showDateTime,
                resultSet.getString("customer_name"),
                resultSet.getString("customer_email"),
                resultSet.getString("customer_phone"),
                resultSet.getInt("seats_booked"),
                resultSet.getDouble("total_price"),
                resultSet.getTimestamp("booking_date").toLocalDateTime()
        );
    }

    private final String query = "SELECT b.*, m.title, s.show_date, s.show_time " +
            "FROM bookings b " +
            "JOIN showtimes s ON b.showtime_id = s.showtime_id " +
            "JOIN movies m ON s.movie_id = m.movie_id " +
            "ORDER BY b.booking_date DESC";

    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                bookings.add(book(resultSet));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    public Booking getBookingById(int bookingId) {
        String query = "SELECT b.*, m.title, s.show_date, s.show_time " +
                "FROM bookings b " +
                "JOIN showtimes s ON b.showtime_id = s.showtime_id " +
                "JOIN movies m ON s.movie_id = m.movie_id " +
                "WHERE b.booking_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, bookingId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String showDateTime = resultSet.getDate("show_date") + " " +
                        resultSet.getTime("show_time");

                return new Booking(
                        resultSet.getInt("booking_id"),
                        resultSet.getInt("showtime_id"),
                        resultSet.getString("title"),
                        showDateTime,
                        resultSet.getString("customer_name"),
                        resultSet.getString("customer_email"),
                        resultSet.getString("customer_phone"),
                        resultSet.getInt("seats_booked"),
                        resultSet.getDouble("total_price"),
                        resultSet.getTimestamp("booking_date").toLocalDateTime()
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addBooking(Booking booking) {
        String query = "INSERT INTO bookings (showtime_id, customer_name, customer_email, " +
                "customer_phone, seats_booked, total_price) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, booking.getShowtimeId());
            statement.setString(2, booking.getCustomerName());
            statement.setString(3, booking.getCustomerEmail());
            statement.setString(4, booking.getCustomerPhone());
            statement.setInt(5, booking.getSeatsBooked());
            statement.setDouble(6, booking.getTotalPrice());

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBooking(Booking booking) {
        String query = "UPDATE bookings SET showtime_id = ?, customer_name = ?, customer_email = ?, " +
                "customer_phone = ?, seats_booked = ?, total_price = ? WHERE booking_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, booking.getShowtimeId());
            statement.setString(2, booking.getCustomerName());
            statement.setString(3, booking.getCustomerEmail());
            statement.setString(4, booking.getCustomerPhone());
            statement.setInt(5, booking.getSeatsBooked());
            statement.setDouble(6, booking.getTotalPrice());
            statement.setInt(7, booking.getBookingId());

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteBooking(int bookingId) {
        String query = "DELETE FROM bookings WHERE booking_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, bookingId);
            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}