package com.carpool.vehicle.dto;

import com.carpool.vehicle.entity.Vehicle;

import java.time.LocalDateTime;

/**
 * Response payload representing vehicle details.
 */
public class VehicleResponse {

    private Long id;
    private Long ownerId;
    private String ownerName;
    private String registrationNumber;
    private String model;
    private Integer totalSeats;
    private String color;
    private LocalDateTime createdAt;

    public VehicleResponse() {
    }

    public VehicleResponse(Long id, Long ownerId, String ownerName, String registrationNumber,
                           String model, Integer totalSeats, String color, LocalDateTime createdAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.totalSeats = totalSeats;
        this.color = color;
        this.createdAt = createdAt;
    }

    public static VehicleResponse fromEntity(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getOwner().getId(),
                vehicle.getOwner().getFullName(),
                vehicle.getRegistrationNumber(),
                vehicle.getModel(),
                vehicle.getTotalSeats(),
                vehicle.getColor(),
                vehicle.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

