package com.cinema.controllers;

import com.cinema.models.Movie;
import com.cinema.models.Showtime;
import com.cinema.service.MovieService;
import com.cinema.service.ShowtimeService;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class ShowtimesController {

    @FXML private TableView<Showtime> showtimesTable;
    @FXML private TableColumn<Showtime, Integer> showtimeIdColumn;
    @FXML private TableColumn<Showtime, String> movieTitleColumn;
    @FXML private TableColumn<Showtime, Integer> screenColumn;
    @FXML private TableColumn<Showtime, LocalDate> dateColumn;
    @FXML private TableColumn<Showtime, LocalTime> timeColumn;
    @FXML private TableColumn<Showtime, Double> priceColumn;
    @FXML private TableColumn<Showtime, Integer> seatsColumn;

    @FXML private ComboBox<String> movieComboBox;
    @FXML private TextField screenField;
    @FXML private DatePicker showDatePicker;
    @FXML private TextField showTimeField;
    @FXML private TextField priceField;
    @FXML private TextField seatsField;
    @FXML private Label messageLabel;

    private final ShowtimeService showtimeService;
    private final MovieService movieService;
    private ObservableList<Showtime> showtimeList = FXCollections.observableArrayList();
    private Map<String, Integer> movieMap = new HashMap<>();
    private Showtime selectedShowtime = null;

    public ShowtimesController() {
        this.showtimeService = new ShowtimeService();
        this.movieService = new MovieService();
    }

    @FXML
    public void initialize() {
        // Setup table columns
        showtimeIdColumn.setCellValueFactory(new PropertyValueFactory<>("showtimeId"));
        movieTitleColumn.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        screenColumn.setCellValueFactory(new PropertyValueFactory<>("screenNumber"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("showDate"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("showTime"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        seatsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));

        // Load data
        loadMoviesIntoComboBox();
        loadShowtimes();

        // Selection listener
        showtimesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedShowtime = newSelection;
                populateFields(newSelection);
            }
        });
    }

    private void loadMoviesIntoComboBox() {
        ObservableList<String> movieTitles = FXCollections.observableArrayList();

        for (Movie movie : movieService.getAllMovies()) {
            movieTitles.add(movie.getTitle());
            movieMap.put(movie.getTitle(), movie.getMovieId());
        }

        movieComboBox.setItems(movieTitles);
    }

    private void loadShowtimes() {
        showtimeList.clear();
        showtimeList.addAll(showtimeService.getAllShowtimes());
        showtimesTable.setItems(showtimeList);
        showMessage("Showtimes loaded successfully", "green");
    }

    private void populateFields(Showtime showtime) {
        movieComboBox.setValue(showtime.getMovieTitle());
        screenField.setText(String.valueOf(showtime.getScreenNumber()));
        showDatePicker.setValue(showtime.getShowDate());
        showTimeField.setText(showtime.getShowTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        priceField.setText(String.valueOf(showtime.getPrice()));
        seatsField.setText(String.valueOf(showtime.getAvailableSeats()));
    }

    @FXML
    public void addShowtime(ActionEvent event) {
        if (movieComboBox.getValue() == null) {
            showMessage("Please select a movie", "red");
            return;
        }

        StringBuilder errorMessage = new StringBuilder();
        int movieId = movieMap.get(movieComboBox.getValue());

        boolean success = showtimeService.addShowtime(
                movieId,
                parseInteger(screenField.getText().trim()),
                showDatePicker.getValue(),
                parseTime(showTimeField.getText().trim()),
                parseDouble(priceField.getText().trim()),
                parseInteger(seatsField.getText().trim()),
                errorMessage
        );

        if (success) {
            showMessage("Showtime added successfully!", "green");
            clearFields(null);
            loadShowtimes();
        } else {
            showMessage(errorMessage.toString(), "red");
        }
    }

    @FXML
    public void updateShowtime(ActionEvent event) {
        if (selectedShowtime == null) {
            showMessage("Please select a showtime to update", "red");
            return;
        }

        if (movieComboBox.getValue() == null) {
            showMessage("Please select a movie", "red");
            return;
        }

        StringBuilder errorMessage = new StringBuilder();
        int movieId = movieMap.get(movieComboBox.getValue());

        boolean success = showtimeService.updateShowtime(
                selectedShowtime.getShowtimeId(),
                movieId,
                parseInteger(screenField.getText().trim()),
                showDatePicker.getValue(),
                parseTime(showTimeField.getText().trim()),
                parseDouble(priceField.getText().trim()),
                parseInteger(seatsField.getText().trim()),
                errorMessage
        );

        if (success) {
            showMessage("Showtime updated successfully!", "green");
            clearFields(null);
            loadShowtimes();
        } else {
            showMessage(errorMessage.toString(), "red");
        }
    }

    @FXML
    public void deleteShowtime(ActionEvent event) {
        Showtime selected = showtimesTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select a showtime to delete", "red");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Showtime");
        alert.setHeaderText("Are you sure you want to delete this showtime?");
        alert.setContentText("This will also delete all associated bookings!");

        if (alert.showAndWait().get() == ButtonType.OK) {
            StringBuilder errorMessage = new StringBuilder();
            boolean success = showtimeService.deleteShowtime(selected.getShowtimeId(), errorMessage);

            if (success) {
                showMessage("Showtime deleted successfully!", "green");
                clearFields(null);
                loadShowtimes();
            } else {
                showMessage(errorMessage.toString(), "red");
            }
        }
    }

    @FXML
    public void clearFields(ActionEvent event) {
        movieComboBox.setValue(null);
        screenField.clear();
        showDatePicker.setValue(null);
        showTimeField.clear();
        priceField.clear();
        seatsField.clear();
        showtimesTable.getSelectionModel().clearSelection();
        selectedShowtime = null;
        messageLabel.setText("");
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value + ":00");
        } catch (Exception e) {
            return null;
        }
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