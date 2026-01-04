package com.cinema.controllers;

import com.cinema.database.DatabaseConnection;
import com.cinema.models.Movie;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class MoviesController {

    @FXML private TableView<Movie> moviesTable;
    @FXML private TableColumn<Movie, Integer> movieIdColumn;
    @FXML private TableColumn<Movie, String> titleColumn;
    @FXML private TableColumn<Movie, String> genreColumn;
    @FXML private TableColumn<Movie, Integer> durationColumn;
    @FXML private TableColumn<Movie, Double> ratingColumn;
    @FXML private TableColumn<Movie, LocalDate> releaseDateColumn;
    @FXML private TableColumn<Movie, String> descriptionColumn;

    @FXML private TextField titleField;
    @FXML private TextField genreField;
    @FXML private TextField durationField;
    @FXML private TextField ratingField;
    @FXML private DatePicker releaseDatePicker;
    @FXML private TextArea descriptionArea;
    @FXML private Label messageLabel;

    private ObservableList<Movie> movieList = FXCollections.observableArrayList();
    private Movie selectedMovie = null;

    @FXML
    public void initialize() throws SQLException {
        movieIdColumn.setCellValueFactory(new PropertyValueFactory<>("movieId"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        genreColumn.setCellValueFactory(new PropertyValueFactory<>("genre"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        releaseDateColumn.setCellValueFactory(new PropertyValueFactory<>("releaseDate"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadMovies();

        moviesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedMovie = newSelection;
                titleField.setText(newSelection.getTitle());
                genreField.setText(newSelection.getGenre());
                durationField.setText(String.valueOf(newSelection.getDuration()));
                ratingField.setText(String.valueOf(newSelection.getRating()));
                releaseDatePicker.setValue(newSelection.getReleaseDate());
                descriptionArea.setText(newSelection.getDescription());
            }
        });
    }

    private void loadMovies() throws SQLException {
        DatabaseConnection connectNow = new DatabaseConnection();
        Connection connectDB = connectNow.getConnection();

        String query = "SELECT * FROM movies ORDER BY movie_id DESC";

        try {
            PreparedStatement preparedStatement = connectDB.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();

            movieList.clear();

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
                movieList.add(movie);
            }

            moviesTable.setItems(movieList);
            showMessage("Movies loaded successfully", "green");

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading movies: " + e.getMessage(), "red");
        }
    }

    @FXML
    public void addMovie(ActionEvent event) throws SQLException {
        if (!validateFields()) return;

        DatabaseConnection connectNow = new DatabaseConnection();
        Connection connectDB = connectNow.getConnection();

        String query = "INSERT INTO movies (title, genre, duration, rating, description, release_date) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement preparedStatement = connectDB.prepareStatement(query);
            preparedStatement.setString(1, titleField.getText().trim());
            preparedStatement.setString(2, genreField.getText().trim());
            preparedStatement.setInt(3, Integer.parseInt(durationField.getText().trim()));
            preparedStatement.setDouble(4, Double.parseDouble(ratingField.getText().trim()));
            preparedStatement.setString(5, descriptionArea.getText().trim());
            preparedStatement.setDate(6, java.sql.Date.valueOf(releaseDatePicker.getValue()));

            int result = preparedStatement.executeUpdate();

            if (result > 0) {
                showMessage("Movie added successfully!", "green");
                clearFields(null);
                loadMovies();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error adding movie: " + e.getMessage(), "red");
        }
    }

    @FXML
    public void updateMovie(ActionEvent event) throws SQLException {
        if (selectedMovie == null) {
            showMessage("Please select a movie to update", "red");
            return;
        }

        if (!validateFields()) return;

        DatabaseConnection connectNow = new DatabaseConnection();
        Connection connectDB = connectNow.getConnection();

        String query = "UPDATE movies SET title = ?, genre = ?, duration = ?, rating = ?, description = ?, release_date = ? WHERE movie_id = ?";

        try {
            PreparedStatement preparedStatement = connectDB.prepareStatement(query);
            preparedStatement.setString(1, titleField.getText().trim());
            preparedStatement.setString(2, genreField.getText().trim());
            preparedStatement.setInt(3, Integer.parseInt(durationField.getText().trim()));
            preparedStatement.setDouble(4, Double.parseDouble(ratingField.getText().trim()));
            preparedStatement.setString(5, descriptionArea.getText().trim());
            preparedStatement.setDate(6, java.sql.Date.valueOf(releaseDatePicker.getValue()));
            preparedStatement.setInt(7, selectedMovie.getMovieId());

            int result = preparedStatement.executeUpdate();

            if (result > 0) {
                showMessage("Movie updated successfully!", "green");
                clearFields(null);
                loadMovies();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error updating movie: " + e.getMessage(), "red");
        }
    }

    @FXML
    public void deleteMovie(ActionEvent event) throws SQLException {
        Movie selected = moviesTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select a movie to delete", "red");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Movie");
        alert.setHeaderText("Are you sure you want to delete this movie?");
        alert.setContentText("Movie: " + selected.getTitle() + "\nThis will also delete all associated showtimes and bookings!");

        if (alert.showAndWait().get() == ButtonType.OK) {
            DatabaseConnection connectNow = new DatabaseConnection();
            Connection connectDB = connectNow.getConnection();

            String query = "DELETE FROM movies WHERE movie_id = ?";

            try {
                PreparedStatement preparedStatement = connectDB.prepareStatement(query);
                preparedStatement.setInt(1, selected.getMovieId());

                int result = preparedStatement.executeUpdate();

                if (result > 0) {
                    showMessage("Movie deleted successfully!", "green");
                    clearFields(null);
                    loadMovies();
                }

            } catch (Exception e) {
                e.printStackTrace();
                showMessage("Error deleting movie: " + e.getMessage(), "red");
            }
        }
    }

    @FXML
    public void clearFields(ActionEvent event) {
        titleField.clear();
        genreField.clear();
        durationField.clear();
        ratingField.clear();
        releaseDatePicker.setValue(null);
        descriptionArea.clear();
        moviesTable.getSelectionModel().clearSelection();
        selectedMovie = null;
        messageLabel.setText("");
    }

    private boolean validateFields() {
        if (titleField.getText().trim().isEmpty()) {
            showMessage("Please enter a title", "red");
            return false;
        }
        if (genreField.getText().trim().isEmpty()) {
            showMessage("Please enter a genre", "red");
            return false;
        }
        if (durationField.getText().trim().isEmpty()) {
            showMessage("Please enter duration", "red");
            return false;
        }
        if (ratingField.getText().trim().isEmpty()) {
            showMessage("Please enter rating", "red");
            return false;
        }
        if (releaseDatePicker.getValue() == null) {
            showMessage("Please select a release date", "red");
            return false;
        }

        try {
            int duration = Integer.parseInt(durationField.getText().trim());
            if (duration <= 0) {
                showMessage("Duration must be positive", "red");
                return false;
            }
        } catch (NumberFormatException e) {
            showMessage("Duration must be a valid number", "red");
            return false;
        }

        try {
            double rating = Double.parseDouble(ratingField.getText().trim());
            if (rating < 0 || rating > 10) {
                showMessage("Rating must be between 0 and 10", "red");
                return false;
            }
        } catch (NumberFormatException e) {
            showMessage("Rating must be a valid number", "red");
            return false;
        }

        return true;
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px; -fx-font-weight: bold;");
    }

    @FXML
    public void goBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/cinema/views/main.fxml"));  // ← Updated
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setTitle("Cinema Booking System");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}