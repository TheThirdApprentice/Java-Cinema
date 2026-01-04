package com.cinema.models;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    private int bookingId;
    private int showtimeId;
    private String movieTitle; // For display
    private String showDateTime; // For display
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private int seatsBooked;
    private double totalPrice;
    private LocalDateTime bookingDate;


    }