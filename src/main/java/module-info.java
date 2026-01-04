module com.cinema {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires static lombok;
    requires com.zaxxer.hikari;

    opens com.cinema to javafx.fxml;
    opens com.cinema.controllers to javafx.fxml;
    opens com.cinema.models to javafx.base;

    exports com.cinema;
    exports com.cinema.controllers;
    exports com.cinema.models;
}