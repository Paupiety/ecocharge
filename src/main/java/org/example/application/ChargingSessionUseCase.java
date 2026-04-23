package org.example.application;

import org.example.domain.service.PricingService;
import org.example.application.port.CharginSessionUseCase;
import org.example.application.port.StationRepository;
import org.example.application.port.SessionRepository;
import org.example.application.port.NotificationPort;
import org.example.domain.enums.StationException;
import org.example.domain.enums.StationState;
import org.example.domain.entity.Session;
import org.example.application.dto.response.StartSessionResult;
import org.example.application.dto.request.StartSessionRequest;
import org.example.domain.entity.Station;

import java.time.LocalDateTime;
import java.util.Optional;

public class ChargingSessionUseCase implements CharginSessionUseCase {
    private final StationRepository stationRepository;
    private final SessionRepository sessionRepository;
    private final NotificationPort notificationPort;

    public ChargingSessionUseCase(StationRepository stationRepository, 
                                   SessionRepository sessionRepository, 
                                   NotificationPort notificationPort) {
        this.stationRepository = stationRepository;
        this.sessionRepository = sessionRepository;
        this.notificationPort = notificationPort;
    }

    // Vérifier que la station n'est pas prise par quelqu'un d'autre
    public Optional<StartSessionResult> startSession(StartSessionRequest startSessionRequest) {
        try {
            Station station = validateStationExists(startSessionRequest.stationId());
            validateStationAvailable(station);
            
            double estimationPrice = calculateEstimationPrice(station, startSessionRequest.estimatedDurationMinutes());
            Session newSession = createSession(station, startSessionRequest, estimationPrice);
            updateStationState(station);

            sessionRepository.save(newSession);
            stationRepository.save(station);

            notificationPort.notifySessionStarted(newSession);

            return Optional.of(new StartSessionResult(startSessionRequest.estimatedDurationMinutes(), estimationPrice));
        } catch (Exception e) {
            notificationPort.notifySessionError(startSessionRequest.userId(), e.getMessage());
            throw new IllegalArgumentException("Erreur lors du démarrage de la session : " + e.getMessage());
        }
    }

    private Station validateStationExists(Long stationId) throws Exception {
        Optional<Station> stationFound = stationRepository.findById(stationId);
        if (stationFound.isEmpty()) {
            throw new Exception(StationException.STATION_NOT_FOUND.getMessage());
        }
        return stationFound.get();
    }

    private void validateStationAvailable(Station station) throws Exception {
        if (station.getState() == StationState.OUT_OF_ORDER) {
            throw new Exception(StationException.STATION_OUT_OF_ORDER.getMessage());
        }
        if (station.getState() != StationState.AVAILABLE) {
            throw new Exception(StationException.STATION_IN_USE.getMessage());
        }
    }

    private double calculateEstimationPrice(Station station, int estimatedDurationMinutes) {
        int hourOfRequest = LocalDateTime.now().getHour();
        return PricingService.calculatePrice(hourOfRequest, estimatedDurationMinutes, station.getPowerInKW());
    }

    private Session createSession(Station station, StartSessionRequest request, double estimationPrice) {
        return new Session(
            station.getId(),
            request.userId(),
            LocalDateTime.now(),
            request.estimatedDurationMinutes(),
            null,
            estimationPrice
        );
    }

    private void updateStationState(Station station) {
        station.setState(StationState.IN_USE);
    }
}


