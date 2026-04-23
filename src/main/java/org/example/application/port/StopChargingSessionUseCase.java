package org.example.application.port;

public interface StopChargingSessionUseCase {
    void stopChargingSession(Long userId, Long stationId);
}
