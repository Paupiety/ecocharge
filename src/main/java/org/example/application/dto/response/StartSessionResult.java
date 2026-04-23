package org.example.application.dto.response;

public record StartSessionResult(
        int estimationDurationMinutes,
        double estimationPrice
) {
}
