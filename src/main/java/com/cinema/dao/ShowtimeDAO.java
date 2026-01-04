package com.cinema.dao;

import com.cinema.database.DatabaseConnection;
import com.cinema.models.Showtime;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShowtimeDAO {

    public List<Showtime> getAllShowtimes() {
        List<Showtime> showtimes = new ArrayList<>();

        String query = "SELECT s.*, m.title FROM showtimes s " +
                "JOIN movies m ON s.movie_id = m.movie_id " +
                "ORDER BY s.show_date DESC, s.show_time DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Showtime showtime = new Showtime(
                        resultSet.getInt("showtime_id"),
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("screen_number"),
                        resultSet.getDate("show_date").toLocalDate(),
                        resultSet.getTime("show_time").toLocalTime(),
                        resultSet.getDouble("price"),
                        resultSet.getInt("available_seats")
                );
                showtimes.add(showtime);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return showtimes;
    }

    public List<Showtime> getUpcomingShowtimes() {
        List<Showtime> showtimes = new ArrayList<>();

        String query = "SELECT s.*, m.title FROM showtimes s " +
                "JOIN movies m ON s.movie_id = m.movie_id " +
                "WHERE s.show_date >= CURDATE() " +
                "ORDER BY s.show_date, s.show_time";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Showtime showtime = new Showtime(
                        resultSet.getInt("showtime_id"),
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("screen_number"),
                        resultSet.getDate("show_date").toLocalDate(),
                        resultSet.getTime("show_time").toLocalTime(),
                        resultSet.getDouble("price"),
                        resultSet.getInt("available_seats")
                );
                showtimes.add(showtime);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return showtimes;
    }

    public Showtime getShowtimeById(int showtimeId) {
        String query = "SELECT s.*, m.title FROM showtimes s " +
                "JOIN movies m ON s.movie_id = m.movie_id " +
                "WHERE s.showtime_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, showtimeId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Showtime(
                        resultSet.getInt("showtime_id"),
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getInt("screen_number"),
                        resultSet.getDate("show_date").toLocalDate(),
                        resultSet.getTime("show_time").toLocalTime(),
                        resultSet.getDouble("price"),
                        resultSet.getInt("available_seats")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addShowtime(Showtime showtime) {
        String query = "INSERT INTO showtimes (movie_id, screen_number, show_date, show_time, price, available_seats) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, showtime.getMovieId());
            statement.setInt(2, showtime.getScreenNumber());
            statement.setDate(3, Date.valueOf(showtime.getShowDate()));
            statement.setTime(4, Time.valueOf(showtime.getShowTime()));
            statement.setDouble(5, showtime.getPrice());
            statement.setInt(6, showtime.getAvailableSeats());

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateShowtime(Showtime showtime) {
        String query = "UPDATE showtimes SET movie_id = ?, screen_number = ?, show_date = ?, " +
                "show_time = ?, price = ?, available_seats = ? WHERE showtime_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, showtime.getMovieId());
            statement.setInt(2, showtime.getScreenNumber());
            statement.setDate(3, Date.valueOf(showtime.getShowDate()));
            statement.setTime(4, Time.valueOf(showtime.getShowTime()));
            statement.setDouble(5, showtime.getPrice());
            statement.setInt(6, showtime.getAvailableSeats());
            statement.setInt(7, showtime.getShowtimeId());

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteShowtime(int showtimeId) {
        String query = "DELETE FROM showtimes WHERE showtime_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, showtimeId);
            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAvailableSeats(int showtimeId, int seatsChange) {
        String query = "UPDATE showtimes SET available_seats = available_seats + ? WHERE showtime_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, seatsChange);
            statement.setInt(2, showtimeId);

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getAvailableSeats(int showtimeId) {
        String query = "SELECT available_seats FROM showtimes WHERE showtime_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, showtimeId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("available_seats");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}