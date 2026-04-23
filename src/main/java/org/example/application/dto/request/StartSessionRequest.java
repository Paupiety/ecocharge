package org.example.application.dto.request;

public record StartSessionRequest(
        Long userId,
        Long stationId,
        int estimatedDurationMinutes
) {}
