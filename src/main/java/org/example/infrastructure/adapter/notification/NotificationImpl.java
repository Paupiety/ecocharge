package org.example.infrastructure.adapter.notification;

import org.example.application.port.NotificationPort;
import org.example.domain.entity.Session;

public class NotificationImpl implements NotificationPort {
    
    @Override
    public void notifySessionStarted(Session session) {
        System.out.println("\n📧 ========== NOTIFICATION ==========");
        System.out.println("✅ Session démarrée avec succès !");
        System.out.println("   Session ID: " + session.getId());
        System.out.println("   Utilisateur ID: " + session.getUserId());
        System.out.println("   Station ID: " + session.getStationId());
        System.out.println("   Date de démarrage: " + session.getStartDate());
        System.out.println("   Durée estimée: " + session.getEstimationDurationMinutes() + " minutes");
        System.out.println("   Prix estimé: " + session.getPrice() + "€");
        System.out.println("====================================\n");
    }

    @Override
    public void notifySessionEnded(Session session) {
        System.out.println("\n📧 ========== NOTIFICATION ==========");
        System.out.println("✅ Session terminée !");
        System.out.println("   Session ID: " + session.getId());
        System.out.println("   Durée réelle: " + session.getRealDurationMinutes() + " minutes");
        System.out.println("   Prix final: " + session.getPrice() + "€");
        System.out.println("====================================\n");
    }

    @Override
    public void notifySessionError(Long userId, String errorMessage) {
        System.out.println("\n📧 ========== NOTIFICATION ERREUR ==========");
        System.out.println("❌ Erreur lors du traitement");
        System.out.println("   Utilisateur ID: " + userId);
        System.out.println("   Message: " + errorMessage);
        System.out.println("=============================================\n");
    }
}

