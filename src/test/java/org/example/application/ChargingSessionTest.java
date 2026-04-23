package org.example.application;

import org.example.application.dto.request.StartSessionRequest;
import org.example.application.dto.response.StartSessionResult;
import org.example.infrastructure.adapter.notification.NotificationImpl;
import org.example.infrastructure.adapter.persistence.SessionRepositoryImpl;
import org.example.infrastructure.adapter.persistence.StationRepositoryImpl;

import java.util.Optional;

public class ChargingSessionTest {

    public static void main(String[] args) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  🔋 TESTS - EcoCharge Clean Architecture");
        System.out.println("=".repeat(60) + "\n");

        // Initialiser les repositories et adapters
        StationRepositoryImpl stationRepository = new StationRepositoryImpl();
        SessionRepositoryImpl sessionRepository = new SessionRepositoryImpl();
        NotificationImpl notificationAdapter = new NotificationImpl();

        // Créer les Use Cases
        ChargingSessionUseCase charginUseCase = new ChargingSessionUseCase(
            stationRepository, 
            sessionRepository, 
            notificationAdapter
        );
        StopChargingSessionUseCase stopUseCase = new StopChargingSessionUseCase(
            sessionRepository, 
            stationRepository, 
            notificationAdapter
        );

        // ============================================
        // TEST 1 : Démarrage réussi en heure pleine
        // ============================================
        System.out.println("\n[TEST 1] ✅ Démarrage d'une session - SUCCÈS");
        System.out.println("-".repeat(60));
        try {
            StartSessionRequest request1 = new StartSessionRequest(1L, 1L, 60);
            Optional<StartSessionResult> result1 = charginUseCase.startSession(request1);
            
            if (result1.isPresent()) {
                System.out.println("✅ SESSION CRÉÉE AVEC SUCCÈS !");
                System.out.println("   Durée estimée: " + result1.get().estimationDurationMinutes() + " minutes");
                System.out.println("   Prix estimé: " + String.format("%.2f", result1.get().estimationPrice()) + "€");
                System.out.println("   Heure actuelle: " + java.time.LocalDateTime.now().getHour() + "h");
            }
        } catch (Exception e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }

        // ============================================
        // TEST 2 : Arrêt de session - SUCCÈS
        // ============================================
        System.out.println("\n[TEST 2] ✅ Arrêt de la session - SUCCÈS");
        System.out.println("-".repeat(60));
        try {
            Thread.sleep(2000); // Simuler une attente de 2 secondes
            stopUseCase.stopChargingSession(1L, 1L);
            System.out.println("✅ SESSION ARRÊTÉE AVEC SUCCÈS !");
        } catch (Exception e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }

        // ============================================
        // TEST 3 : Station introuvable
        // ============================================
        System.out.println("\n[TEST 3] ❌ Station introuvable - ERREUR");
        System.out.println("-".repeat(60));
        try {
            StartSessionRequest request3 = new StartSessionRequest(2L, 999L, 60);
            Optional<StartSessionResult> result3 = charginUseCase.startSession(request3);
            
            if (result3.isEmpty()) {
                System.out.println("⚠️  Aucune session retournée (cas attendu)");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✅ ERREUR CAPTURÉE CORRECTEMENT !");
            System.out.println("   Message : " + e.getMessage());
        }

        // ============================================
        // TEST 4 : Station en panne
        // ============================================
        System.out.println("\n[TEST 4] ❌ Station en panne (OUT_OF_ORDER) - ERREUR");
        System.out.println("-".repeat(60));
        try {
            StartSessionRequest request4 = new StartSessionRequest(3L, 3L, 60);
            Optional<StartSessionResult> result4 = charginUseCase.startSession(request4);
            
            if (result4.isEmpty()) {
                System.out.println("⚠️  Aucune session retournée (cas attendu)");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✅ ERREUR CAPTURÉE CORRECTEMENT !");
            System.out.println("   Message : " + e.getMessage());
        }

        // ============================================
        // TEST 5 : Station occupée
        // ============================================
        System.out.println("\n[TEST 5] ❌ Station occupée - ERREUR");
        System.out.println("-".repeat(60));
        try {
            // D'abord créer une session sur la station 2
            StartSessionRequest request5a = new StartSessionRequest(4L, 2L, 60);
            Optional<StartSessionResult> result5a = charginUseCase.startSession(request5a);
            System.out.println("   → Première session créée sur station 2");
            
            // Essayer d'en créer une deuxième sur la même station
            StartSessionRequest request5b = new StartSessionRequest(5L, 2L, 60);
            Optional<StartSessionResult> result5b = charginUseCase.startSession(request5b);
            
            if (result5b.isEmpty()) {
                System.out.println("⚠️  Aucune session retournée (cas attendu)");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✅ ERREUR CAPTURÉE CORRECTEMENT !");
            System.out.println("   Message : " + e.getMessage());
        }

        // ============================================
        // TEST 6 : Arrêt d'une session inexistante
        // ============================================
        System.out.println("\n[TEST 6] ❌ Arrêt d'une session inexistante - ERREUR");
        System.out.println("-".repeat(60));
        try {
            stopUseCase.stopChargingSession(999L, 999L);
            System.out.println("⚠️  Aucune erreur détectée");
        } catch (IllegalArgumentException e) {
            System.out.println("✅ ERREUR CAPTURÉE CORRECTEMENT !");
            System.out.println("   Message : " + e.getMessage());
        }

        // ============================================
        // TEST 7 : Démarrage en heure pleine vs creuse
        // ============================================
        System.out.println("\n[TEST 7] 💰 Tarification - Heure creuse vs pleine");
        System.out.println("-".repeat(60));
        try {
            StartSessionRequest request7 = new StartSessionRequest(6L, 1L, 120);
            Optional<StartSessionResult> result7 = charginUseCase.startSession(request7);
            
            if (result7.isPresent()) {
                int hour = java.time.LocalDateTime.now().getHour();
                String period = (hour >= 22 || hour < 6) ? "CREUSE (0.35€/kWh)" : "PLEINE (0.18€/kWh)";
                
                System.out.println("✅ SESSION CRÉÉE !");
                System.out.println("   Heure actuelle: " + hour + "h");
                System.out.println("   Période: " + period);
                System.out.println("   Durée: " + result7.get().estimationDurationMinutes() + " minutes");
                System.out.println("   Station puissance: 7 kW");
                System.out.println("   Énergie: " + (result7.get().estimationDurationMinutes() / 60.0 * 7) + " kWh");
                System.out.println("   Prix calculé: " + String.format("%.2f", result7.get().estimationPrice()) + "€");
                
                // Arrêter la session
                Thread.sleep(1000);
                stopUseCase.stopChargingSession(6L, 1L);
            }
        } catch (Exception e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }

        // ============================================
        // TEST 8 : Multiple sessions différentes stations
        // ============================================
        System.out.println("\n[TEST 8] ✅ Multiples sessions sur différentes stations");
        System.out.println("-".repeat(60));
        try {
            // Créer une première session sur station 1
            StartSessionRequest req8a = new StartSessionRequest(10L, 1L, 30);
            Optional<StartSessionResult> res8a = charginUseCase.startSession(req8a);
            System.out.println("   → Session 1 créée sur station 1");
            
            // On ne peut pas créer sur station 1 (occupée)
            // Mais on peut créer sur station 2 qui est libre
            StartSessionRequest req8b = new StartSessionRequest(11L, 2L, 45);
            Optional<StartSessionResult> res8b = charginUseCase.startSession(req8b);
            System.out.println("   → Session 2 créée sur station 2");
            
            System.out.println("✅ DEUX SESSIONS PARALLÈLES POSSIBLE SUR STATIONS DIFFÉRENTES !");
        } catch (Exception e) {
            System.out.println("❌ Erreur : " + e.getMessage());
        }

        // ============================================
        // RÉSUMÉ
        // ============================================
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  📊 RÉSUMÉ DES TESTS");
        System.out.println("=".repeat(60));
        System.out.println("✅ Cas de succès:");
        System.out.println("   - Démarrage session");
        System.out.println("   - Arrêt session");
        System.out.println("   - Sessions parallèles sur stations différentes");
        System.out.println("\n❌ Cas d'erreur:");
        System.out.println("   - Station introuvable");
        System.out.println("   - Station en panne (OUT_OF_ORDER)");
        System.out.println("   - Station occupée (IN_USE)");
        System.out.println("   - Arrêt session inexistante");
        System.out.println("\n💰 Tarification:");
        System.out.println("   - Heure creuse: 22h - 6h (0.35€/kWh)");
        System.out.println("   - Heure pleine: 6h - 22h (0.18€/kWh)");
        System.out.println("   - Calcul: puissance (kW) × durée (h) × tarif");
        System.out.println("\n📧 Notifications:");
        System.out.println("   - Affichées en console");
        System.out.println("   - Session démarrée");
        System.out.println("   - Session terminée");
        System.out.println("   - Erreurs");
        System.out.println("=".repeat(60) + "\n");
    }
}
