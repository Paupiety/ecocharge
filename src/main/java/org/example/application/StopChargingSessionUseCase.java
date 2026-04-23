package org.example.application;

import org.example.application.port.NotificationPort;
import org.example.application.port.SessionRepository;
import org.example.application.port.StationRepository;
import org.example.domain.enums.SessionException;
import org.example.domain.enums.StationException;
import org.example.domain.enums.StationState;
import org.example.domain.entity.Session;
import org.example.domain.entity.Station;

import java.time.LocalDateTime;
import java.util.Optional;

public class StopChargingSessionUseCase {
    private final SessionRepository sessionRepository;
    private final StationRepository stationRepository;
    private final NotificationPort notificationPort;

    public StopChargingSessionUseCase(SessionRepository sessionRepository, 
                                      StationRepository stationRepository, 
                                      NotificationPort notificationPort) {
        this.sessionRepository = sessionRepository;
        this.stationRepository = stationRepository;
        this.notificationPort = notificationPort;
    }

    public void stopChargingSession(Long userId, Long stationId) {
        try {
            Session session = findActiveSession(userId, stationId);
            Station station = findStation(stationId);

            updateSessionDuration(session);
            updateStationState(station);

            sessionRepository.save(session);
            stationRepository.save(station);

            notificationPort.notifySessionEnded(session);
        } catch (Exception e) {
            notificationPort.notifySessionError(userId, e.getMessage());
            throw new IllegalArgumentException("Erreur lors de l'arrêt de la session : " + e.getMessage());
        }
    }

    private Session findActiveSession(Long userId, Long stationId) throws Exception {
        Optional<Session> session = sessionRepository.findByUserIdAndStationId(userId, stationId);
        if (session.isEmpty()) {
            throw new Exception(SessionException.SESSION_NOT_FOUND.getMessage());
        }
        return session.get();
    }

    private Station findStation(Long stationId) throws Exception {
        Optional<Station> station = stationRepository.findById(stationId);
        if (station.isEmpty()) {
            throw new Exception(StationException.STATION_NOT_FOUND.getMessage());
        }
        return station.get();
    }

    private void updateSessionDuration(Session session) {
        long realDurationMinutes = java.time.temporal.ChronoUnit.MINUTES.between(
            session.getStartDate(),
            LocalDateTime.now()
        );
        session.setRealDurationMinutes((int) realDurationMinutes);
    }


    private void updateStationState(Station station) {
        station.setState(StationState.AVAILABLE);
    }
}
