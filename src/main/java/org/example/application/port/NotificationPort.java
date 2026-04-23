package org.example.application.port;

import org.example.domain.entity.Session;

public interface NotificationPort {
    void notifySessionStarted(Session session);
    void notifySessionEnded(Session session);
    void notifySessionError(Long userId, String errorMessage);
}

