package org.example.domain.entity;

import java.time.LocalDateTime;

public class Session {
    private Long id;
    private Long stationId;
    private Long userId;
    private LocalDateTime startDate;
    private int estimationDurationMinutes;
    private Integer realDurationMinutes;
    private Double price;

    public Session() {
    }

    public Session(Long stationId, Long userId, LocalDateTime startDate, int estimationDurationMinutes, Integer realDurationMinutes, Double price) {
        this.stationId = stationId;
        this.userId = userId;
        this.startDate = startDate;
        this.estimationDurationMinutes = estimationDurationMinutes;
        this.realDurationMinutes = realDurationMinutes;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public int getEstimationDurationMinutes() {
        return estimationDurationMinutes;
    }

    public void setEstimationDurationMinutes(int estimationDurationMinutes) {
        this.estimationDurationMinutes = estimationDurationMinutes;
    }

    public Integer getRealDurationMinutes() {
        return realDurationMinutes;
    }

    public void setRealDurationMinutes(Integer realDurationMinutes) {
        this.realDurationMinutes = realDurationMinutes;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
