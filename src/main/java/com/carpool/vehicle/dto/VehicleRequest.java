package com.carpool.vehicle.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating a vehicle.
 */
public class VehicleRequest {

    @NotBlank(message = "Registration number is required")
    @Size(min = 4, max = 30, message = "Registration number must be between 4 and 30 characters")
    private String registrationNumber;

    @NotBlank(message = "Vehicle model is required")
    @Size(min = 2, max = 60, message = "Vehicle model must be between 2 and 60 characters")
    private String model;

    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "Vehicle must have at least 1 seat")
    @Max(value = 10, message = "Vehicle cannot have more than 10 seats")
    private Integer totalSeats;

    private String color;

    public VehicleRequest() {
    }

    public VehicleRequest(String registrationNumber, String model, Integer totalSeats, String color) {
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.totalSeats = totalSeats;
        this.color = color;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
