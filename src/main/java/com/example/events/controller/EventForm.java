package com.example.events.controller;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class EventForm {

    @NotBlank(message = "Enter a title.")
    @Size(max = 160, message = "Title must be 160 characters or fewer.")
    private String title;

    @NotNull(message = "Choose a date.")
    @FutureOrPresent(message = "Event date cannot be in the past.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @NotBlank(message = "Enter a venue.")
    @Size(max = 160, message = "Venue must be 160 characters or fewer.")
    private String venue;

    @NotNull(message = "Enter a capacity.")
    @Min(value = 1, message = "Capacity must be at least 1.")
    private Integer capacity = 50;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}
