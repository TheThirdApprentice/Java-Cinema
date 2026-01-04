package com.cinema.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    private int movieId;
    private String title;
    private String genre;
    private int duration;
    private double rating;
    private String description;
    private LocalDate releaseDate;
}