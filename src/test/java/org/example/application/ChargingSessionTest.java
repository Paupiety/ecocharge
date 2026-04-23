package org.example.application;

import org.example.application.dto.request.StartSessionRequest;
import org.example.application.dto.response.StartSessionResult;
import org.example.application.spies.NotificationSpy;
import org.example.application.spies.SessionRepositorySpy;
import org.example.application.spies.StationRepositorySpy;
import org.example.domain.entity.Station;
import org.example.domain.enums.StationState;

import java.util.Optional;

public class ChargingSessionTest {

    public static void main(String[] args) {
        System.out.println("=== Démarrage des tests ChargingSessionUseCase ===");
        
        ChargingSessionTest test = new ChargingSessionTest();
        
        // Test 1
        System.out.println("Test 1: Station valide...");
        try {
            test.testStartSession_WithValidStation_ShouldReturnSuccessResult();
            System.out.println("Test 1 réussi: Station valide");
        } catch (Exception e) {
            System.err.println("Test 1 ECHEC: " + e.getMessage());
        }
        
        // Test 2
        System.out.println("Test 2: Station inexistante...");
        try {
            test.testStartSession_WithNonExistentStation_ShouldThrowException();
            System.out.println("Test 2 réussi: Station inexistante");
        } catch (Exception e) {
            System.err.println("Test 2 ECHEC: " + e.getMessage());
        }
        
        // Test 3
        System.out.println("Test 3: Station en cours d'utilisation...");
        try {
            test.testStartSession_WithStationInUse_ShouldThrowException();
            System.out.println("Test 3 réussi: Station en cours d'utilisation");
        } catch (Exception e) {
            System.err.println("Test 3 ECHEC: " + e.getMessage());
        }
    }

    public void testStartSession_WithValidStation_ShouldReturnSuccessResult() {
        try {
            // ARRANGE
            StationRepositorySpy stationRepositorySpy = new StationRepositorySpy();
            SessionRepositorySpy sessionRepositorySpy = new SessionRepositorySpy();
            NotificationSpy notificationSpy = new NotificationSpy();
            
            Station availableStation = new Station(1L, 50);
            availableStation.setState(StationState.AVAILABLE);
            stationRepositorySpy.findByIdReturn = availableStation;
            
            StartSessionRequest request = new StartSessionRequest(123L, 1L, 60);
            ChargingSessionUseCase useCase = new ChargingSessionUseCase(
                stationRepositorySpy, sessionRepositorySpy, notificationSpy);

            // ACT
            Optional<StartSessionResult> result = useCase.startSession(request);

            // ASSERT
            // Vérification du résultat
            assert result.isPresent();
            assert result.get().estimationDurationMinutes() == 60;
            assert result.get().estimationPrice() > 0;
            
            // Vérification des appels aux repositories via les spies
            assert stationRepositorySpy.findByIdWasCalled;
            assert stationRepositorySpy.saveWasCalled;
            assert stationRepositorySpy.saveArg.getState() == StationState.IN_USE;
            
            assert sessionRepositorySpy.saveWasCalled;
            assert sessionRepositorySpy.saveArg.getStationId().equals(1L);
            assert sessionRepositorySpy.saveArg.getUserId().equals(123L);
            
            assert notificationSpy.notifySessionStartedWasCalled;
            assert notificationSpy.notifySessionStartedArg != null;
            
        } catch (Exception e) {
            System.err.println("ECHEC Test 1 (Station valide): " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Test 1 a echoue", e);
        }
    }

    public void testStartSession_WithNonExistentStation_ShouldThrowException() {
        try {
            // ARRANGE
            StationRepositorySpy stationRepositorySpy = new StationRepositorySpy();
            SessionRepositorySpy sessionRepositorySpy = new SessionRepositorySpy();
            NotificationSpy notificationSpy = new NotificationSpy();
            
            stationRepositorySpy.findByIdReturn = null;
            
            StartSessionRequest request = new StartSessionRequest(123L, 999L, 60);
            ChargingSessionUseCase useCase = new ChargingSessionUseCase(
                stationRepositorySpy, sessionRepositorySpy, notificationSpy);

            // ACT & ASSERT
            try {
                useCase.startSession(request);
                assert false;
            } catch (IllegalArgumentException e) {
                // Vérification de l'exception
                assert e.getMessage().contains("Erreur lors du démarrage de la session");
                
                // Vérification que les notifications d'erreur sont envoyées
                assert notificationSpy.notifySessionErrorWasCalled;
                assert notificationSpy.notifySessionErrorUserIdArg.equals(123L);
                
                // Vérification que la session n'est pas sauvegardée en cas d'erreur
                assert !sessionRepositorySpy.saveWasCalled;
            }
            
        } catch (Exception e) {
            System.err.println("ECHEC Test 2 (Station inexistante): " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Test 2 a echoue", e);
        }
    }

    public void testStartSession_WithStationInUse_ShouldThrowException() {
        try {
            // ARRANGE
            StationRepositorySpy stationRepositorySpy = new StationRepositorySpy();
            SessionRepositorySpy sessionRepositorySpy = new SessionRepositorySpy();
            NotificationSpy notificationPortSpy = new NotificationSpy();
            
            Station stationInUse = new Station(1L, 50);
            stationInUse.setState(StationState.IN_USE); // Station déjà utilisée
            stationRepositorySpy.findByIdReturn = stationInUse;
            
            StartSessionRequest request = new StartSessionRequest(123L, 1L, 60);
            ChargingSessionUseCase useCase = new ChargingSessionUseCase(
                stationRepositorySpy, sessionRepositorySpy, notificationPortSpy);

            // ACT & ASSERT
            try {
                useCase.startSession(request);
                assert false;
            } catch (IllegalArgumentException e) {
                // Vérification de l'exception
                assert e.getMessage().contains("Erreur lors du démarrage de la session");
                
                // Vérification des appels via les spies
                assert stationRepositorySpy.findByIdWasCalled;
                assert !stationRepositorySpy.saveWasCalled;
                assert !sessionRepositorySpy.saveWasCalled;
                
                assert notificationPortSpy.notifySessionErrorWasCalled;
                assert !notificationPortSpy.notifySessionStartedWasCalled;
            }
            
        } catch (Exception e) {
            System.err.println("ECHEC Test 3 (Station en cours d'utilisation): " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Test 3 a echoue", e);
        }
    }
}
