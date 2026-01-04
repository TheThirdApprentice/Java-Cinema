package com.cinema.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Showtime {
    private int showtimeId;
    private int movieId;
    private String movieTitle;
    private int screenNumber;
    private LocalDate showDate;
    private LocalTime showTime;
    private double price;
    private int availableSeats;
}