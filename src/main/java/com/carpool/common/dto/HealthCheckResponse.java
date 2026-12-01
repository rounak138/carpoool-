package com.carpool.common.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing system health status.
 */
public class HealthCheckResponse {

    private String status;
    private String application;
    private String environment;
    private LocalDateTime timestamp;

    public HealthCheckResponse() {
    }

    public HealthCheckResponse(String status, String application, String environment, LocalDateTime timestamp) {
        this.status = status;
        this.application = application;
        this.environment = environment;
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApplication() {
        return application;
    }

    public void setApplication(String application) {
        this.application = application;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
