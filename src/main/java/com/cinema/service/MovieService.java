package com.cinema.service;

import com.cinema.dao.MovieDAO;
import com.cinema.models.Movie;

import java.time.LocalDate;
import java.util.List;

public class MovieService {

    private final MovieDAO movieDAO;

    public MovieService() {
        this.movieDAO = new MovieDAO();
    }

    /**
     * Get all movies from database
     */
    public List<Movie> getAllMovies() {
        return movieDAO.getAllMovies();
    }

    /**
     * Get a specific movie by ID
     */
    public Movie getMovieById(int movieId) {
        return movieDAO.getMovieById(movieId);
    }

    /**
     * Add a new movie with validation
     */
    public boolean addMovie(String title, String genre, int duration, double rating,
                            String description, LocalDate releaseDate, StringBuilder errorMessage) {

        // Validation
        if (!validateMovieData(title, genre, duration, rating, releaseDate, errorMessage)) {
            return false;
        }

        // Create movie object
        Movie movie = new Movie(0, title, genre, duration, rating, description, releaseDate);

        // Save to database
        boolean success = movieDAO.addMovie(movie);

        if (!success) {
            errorMessage.append("Failed to add movie to database");
        }

        return success;
    }

    /**
     * Update an existing movie with validation
     */
    public boolean updateMovie(int movieId, String title, String genre, int duration,
                               double rating, String description, LocalDate releaseDate,
                               StringBuilder errorMessage) {

        // Validation
        if (!validateMovieData(title, genre, duration, rating, releaseDate, errorMessage)) {
            return false;
        }

        // Create movie object
        Movie movie = new Movie(movieId, title, genre, duration, rating, description, releaseDate);

        // Update in database
        boolean success = movieDAO.updateMovie(movie);

        if (!success) {
            errorMessage.append("Failed to update movie in database");
        }

        return success;
    }

    /**
     * Delete a movie
     */
    public boolean deleteMovie(int movieId, StringBuilder errorMessage) {
        if (movieId <= 0) {
            errorMessage.append("Invalid movie ID");
            return false;
        }

        boolean success = movieDAO.deleteMovie(movieId);

        if (!success) {
            errorMessage.append("Failed to delete movie. It may have associated showtimes.");
        }

        return success;
    }

    /**
     * Validate movie data
     */
    private boolean validateMovieData(String title, String genre, int duration,
                                      double rating, LocalDate releaseDate,
                                      StringBuilder errorMessage) {

        if (title == null || title.trim().isEmpty()) {
            errorMessage.append("Title is required");
            return false;
        }

        if (title.length() > 200) {
            errorMessage.append("Title must be less than 200 characters");
            return false;
        }

        if (genre == null || genre.trim().isEmpty()) {
            errorMessage.append("Genre is required");
            return false;
        }

        if (duration <= 0) {
            errorMessage.append("Duration must be positive");
            return false;
        }

        if (duration > 500) {
            errorMessage.append("Duration seems unrealistic (max 500 minutes)");
            return false;
        }

        if (rating < 0 || rating > 10) {
            errorMessage.append("Rating must be between 0 and 10");
            return false;
        }

        if (releaseDate == null) {
            errorMessage.append("Release date is required");
            return false;
        }

        if (releaseDate.isAfter(LocalDate.now().plusYears(5))) {
            errorMessage.append("Release date seems too far in the future");
            return false;
        }

        return true;
    }
}