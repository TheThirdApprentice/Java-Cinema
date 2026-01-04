package com.cinema.dao;

import com.cinema.database.DatabaseConnection;
import com.cinema.models.Movie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {

    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();

        // NEW: Get connection from HikariCP pool
        String query = "SELECT * FROM movies ORDER BY movie_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Movie movie = new Movie(
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getString("genre"),
                        resultSet.getInt("duration"),
                        resultSet.getDouble("rating"),
                        resultSet.getString("description"),
                        resultSet.getDate("release_date").toLocalDate()
                );
                movies.add(movie);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Connection automatically closed by try-with-resources

        return movies;
    }

    public Movie getMovieById(int movieId) {
        String query = "SELECT * FROM movies WHERE movie_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, movieId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Movie(
                        resultSet.getInt("movie_id"),
                        resultSet.getString("title"),
                        resultSet.getString("genre"),
                        resultSet.getInt("duration"),
                        resultSet.getDouble("rating"),
                        resultSet.getString("description"),
                        resultSet.getDate("release_date").toLocalDate()
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addMovie(Movie movie) {
        String query = "INSERT INTO movies (title, genre, duration, rating, description, release_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, movie.getTitle());
            statement.setString(2, movie.getGenre());
            statement.setInt(3, movie.getDuration());
            statement.setDouble(4, movie.getRating());
            statement.setString(5, movie.getDescription());
            statement.setDate(6, Date.valueOf(movie.getReleaseDate()));

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMovie(Movie movie) {
        String query = "UPDATE movies SET title = ?, genre = ?, duration = ?, rating = ?, description = ?, release_date = ? WHERE movie_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, movie.getTitle());
            statement.setString(2, movie.getGenre());
            statement.setInt(3, movie.getDuration());
            statement.setDouble(4, movie.getRating());
            statement.setString(5, movie.getDescription());
            statement.setDate(6, Date.valueOf(movie.getReleaseDate()));
            statement.setInt(7, movie.getMovieId());

            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMovie(int movieId) {
        String query = "DELETE FROM movies WHERE movie_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, movieId);
            int result = statement.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}