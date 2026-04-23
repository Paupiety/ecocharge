package org.example;

import org.example.application.ChargingSessionUseCase;
import org.example.application.StopChargingSessionUseCase;
import org.example.application.dto.request.StartSessionRequest;
import org.example.application.dto.response.StartSessionResult;
import org.example.application.port.NotificationPort;
import org.example.application.port.SessionRepository;
import org.example.application.port.StationRepository;
import org.example.domain.entity.Station;
import org.example.infrastructure.adapter.notification.NotificationImpl;
import org.example.infrastructure.adapter.persistence.SessionRepositoryImpl;
import org.example.infrastructure.adapter.persistence.StationRepositoryImpl;

import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        System.out.println("--------- EcoCharge ----------");

        StationRepository stationRepository = new StationRepositoryImpl();
        SessionRepository sessionRepository = new SessionRepositoryImpl();
        NotificationPort notificationPort = new NotificationImpl();

        ChargingSessionUseCase chargingSessionUseCase = new ChargingSessionUseCase(
            stationRepository, sessionRepository, notificationPort);
        
        StopChargingSessionUseCase stopChargingSessionUseCase = new StopChargingSessionUseCase(
            sessionRepository, stationRepository, notificationPort);

        System.out.println("Etat initial des stations:");
        afficherEtatStation(stationRepository, 1L, "S01");
        afficherEtatStation(stationRepository, 2L, "S02");
        System.out.println();

        try {
            System.out.println("Scénario 1: Utilisateur A démarre une recharge sur la borne S01 (disponible)\n");

            StartSessionRequest requestA = new StartSessionRequest(101L, 1L, 60);
            Optional<StartSessionResult> resultA = chargingSessionUseCase.startSession(requestA);
            
            if (resultA.isPresent()) {
                StartSessionResult result = resultA.get();
                System.out.println("Session créée");
                System.out.println("Durée estimée: " + result.estimationDurationMinutes() + " minutes");
                System.out.println("Coût estimé: " + result.estimationPrice() + " euros");
                afficherEtatStation(stationRepository, 1L, "S01");
            }

            System.out.println("SCénario 2: Utilisateur B tente de démarrer sur la même borne S01 (déjà occupée)");

            StartSessionRequest requestB = new StartSessionRequest(102L, 1L, 30);
            try {
                Optional<StartSessionResult> resultB = chargingSessionUseCase.startSession(requestB);
                if (resultB.isEmpty()) {
                    System.out.println("Session rejetée - Borne deja occupée");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erreurs : " + e.getMessage());
                System.out.println("Aucune session créée pour l'utilisateur B");
                afficherEtatStation(stationRepository, 1L, "S01");
            }

            System.out.println("Utilisateur A arrête sa session");

            Thread.sleep(2000); // 2 secondes
            
            stopChargingSessionUseCase.stopChargingSession(101L, 1L);

        } catch (Exception e) {
            System.err.println("ERREUR GENERALE: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Etat des stations");
        afficherEtatStation(stationRepository, 1L, "S01");
        afficherEtatStation(stationRepository, 2L, "S02");
    }

    private static void afficherEtatStation(StationRepository stationRepository, Long stationId, String nom) {
        Optional<Station> station = stationRepository.findById(stationId);
        if (station.isPresent()) {
            Station s = station.get();
            System.out.println("   " + nom + " (ID: " + s.getId() + ") - " + s.getPowerInKW() + "kW - " + s.getState());
        } else {
            System.out.println("   " + nom + " - Station non trouvée");
        }
    }
}
