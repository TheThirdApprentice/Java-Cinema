package com.cinema.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainController {

    @FXML
    public void openMovies(ActionEvent event) {
        loadScene(event, "views/movies.fxml", "Movies Management");  // ← Updated
    }

    @FXML
    public void openShowtimes(ActionEvent event) {
        loadScene(event, "views/showtimes.fxml", "Showtimes Management");  // ← Updated
    }

    @FXML
    public void openBookings(ActionEvent event) {
        loadScene(event, "views/bookings.fxml", "Bookings Management");  // ← Updated
    }

    @FXML
    public void exitApp(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void loadScene(ActionEvent event, String fxmlFile, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/cinema/" + fxmlFile));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}