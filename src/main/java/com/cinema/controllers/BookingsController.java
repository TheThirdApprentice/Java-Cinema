package com.cinema.controllers;

import com.cinema.models.Booking;
import com.cinema.models.Showtime;
import com.cinema.service.BookingService;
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

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class BookingsController {

    @FXML private TableView<Booking> bookingsTable;
    @FXML private TableColumn<Booking, Integer> bookingIdColumn;
    @FXML private TableColumn<Booking, String> movieTitleColumn;
    @FXML private TableColumn<Booking, String> showDateTimeColumn;
    @FXML private TableColumn<Booking, String> customerNameColumn;
    @FXML private TableColumn<Booking, String> emailColumn;
    @FXML private TableColumn<Booking, String> phoneColumn;
    @FXML private TableColumn<Booking, Integer> seatsColumn;
    @FXML private TableColumn<Booking, Double> totalColumn;

    @FXML private ComboBox<String> showtimeComboBox;
    @FXML private TextField customerNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField seatsField;
    @FXML private Label totalPriceLabel;
    @FXML private Label messageLabel;

    private final BookingService bookingService;
    private final ShowtimeService showtimeService;
    private ObservableList<Booking> bookingList = FXCollections.observableArrayList();
    private Map<String, Integer> showtimeMap = new HashMap<>();
    private Booking selectedBooking = null;

    public BookingsController() {
        this.bookingService = new BookingService();
        this.showtimeService = new ShowtimeService();
    }

    @FXML
    public void initialize() {
        // Setup table columns
        bookingIdColumn.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        movieTitleColumn.setCellValueFactory(new PropertyValueFactory<>("movieTitle"));
        showDateTimeColumn.setCellValueFactory(new PropertyValueFactory<>("showDateTime"));
        customerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("customerEmail"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("customerPhone"));
        seatsColumn.setCellValueFactory(new PropertyValueFactory<>("seatsBooked"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        // Load data
        loadShowtimesIntoComboBox();
        loadBookings();

        // Update total price when seats or showtime changes
        seatsField.textProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
        showtimeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());

        // Selection listener
        bookingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedBooking = newSelection;
                populateFields(newSelection);
            }
        });
    }

    private void loadShowtimesIntoComboBox() {
        ObservableList<String> showtimeDisplays = FXCollections.observableArrayList();

        for (Showtime showtime : showtimeService.getUpcomingShowtimes()) {
            String display = showtime.getMovieTitle() + " - " +
                    showtime.getShowDate() + " " +
                    showtime.getShowTime() +
                    " (Screen " + showtime.getScreenNumber() + ")";
            showtimeDisplays.add(display);
            showtimeMap.put(display, showtime.getShowtimeId());
        }

        showtimeComboBox.setItems(showtimeDisplays);
    }

    private void loadBookings() {
        bookingList.clear();
        bookingList.addAll(bookingService.getAllBookings());
        bookingsTable.setItems(bookingList);
        showMessage("Bookings loaded successfully", "green");
    }

    private void populateFields(Booking booking) {
        // Find the showtime display string
        for (Map.Entry<String, Integer> entry : showtimeMap.entrySet()) {
            if (entry.getValue() == booking.getShowtimeId()) {
                showtimeComboBox.setValue(entry.getKey());
                break;
            }
        }
        customerNameField.setText(booking.getCustomerName());
        emailField.setText(booking.getCustomerEmail());
        phoneField.setText(booking.getCustomerPhone());
        seatsField.setText(String.valueOf(booking.getSeatsBooked()));
    }

    private void updateTotalPrice() {
        if (showtimeComboBox.getValue() != null && !seatsField.getText().trim().isEmpty()) {
            try {
                int showtimeId = showtimeMap.get(showtimeComboBox.getValue());
                int seats = Integer.parseInt(seatsField.getText().trim());
                double total = bookingService.calculateTotalPrice(showtimeId, seats);
                totalPriceLabel.setText(String.format("Total: %.2f MAD", total));
            } catch (Exception e) {
                totalPriceLabel.setText("Total: 0.00 MAD");
            }
        } else {
            totalPriceLabel.setText("Total: 0.00 MAD");
        }
    }

    @FXML
    public void addBooking(ActionEvent event) {
        if (showtimeComboBox.getValue() == null) {
            showMessage("Please select a showtime", "red");
            return;
        }

        StringBuilder errorMessage = new StringBuilder();
        int showtimeId = showtimeMap.get(showtimeComboBox.getValue());

        boolean success = bookingService.createBooking(
                showtimeId,
                customerNameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                parseInteger(seatsField.getText().trim()),
                errorMessage
        );

        if (success) {
            showMessage("Booking created successfully!", "green");
            clearFields(null);
            loadBookings();
            loadShowtimesIntoComboBox(); // Refresh to show updated seat counts
        } else {
            showMessage(errorMessage.toString(), "red");
        }
    }

    @FXML
    public void updateBooking(ActionEvent event) {
        if (selectedBooking == null) {
            showMessage("Please select a booking to update", "red");
            return;
        }

        if (showtimeComboBox.getValue() == null) {
            showMessage("Please select a showtime", "red");
            return;
        }

        StringBuilder errorMessage = new StringBuilder();
        int showtimeId = showtimeMap.get(showtimeComboBox.getValue());
        int newSeats = parseInteger(seatsField.getText().trim());
        int oldSeats = selectedBooking.getSeatsBooked();

        boolean success = bookingService.updateBooking(
                selectedBooking.getBookingId(),
                showtimeId,
                customerNameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                newSeats,
                oldSeats,
                errorMessage
        );

        if (success) {
            showMessage("Booking updated successfully!", "green");
            clearFields(null);
            loadBookings();
            loadShowtimesIntoComboBox();
        } else {
            showMessage(errorMessage.toString(), "red");
        }
    }

    @FXML
    public void deleteBooking(ActionEvent event) {
        Booking selected = bookingsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select a booking to cancel", "red");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Booking");
        alert.setHeaderText("Are you sure you want to cancel this booking?");
        alert.setContentText("Customer: " + selected.getCustomerName());

        if (alert.showAndWait().get() == ButtonType.OK) {
            StringBuilder errorMessage = new StringBuilder();
            boolean success = bookingService.cancelBooking(selected.getBookingId(), errorMessage);

            if (success) {
                showMessage("Booking cancelled successfully!", "green");
                clearFields(null);
                loadBookings();
                loadShowtimesIntoComboBox();
            } else {
                showMessage(errorMessage.toString(), "red");
            }
        }
    }

    @FXML
    public void clearFields(ActionEvent event) {
        showtimeComboBox.setValue(null);
        customerNameField.clear();
        emailField.clear();
        phoneField.clear();
        seatsField.clear();
        totalPriceLabel.setText("Total: 0.00 MAD");
        bookingsTable.getSelectionModel().clearSelection();
        selectedBooking = null;
        messageLabel.setText("");
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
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