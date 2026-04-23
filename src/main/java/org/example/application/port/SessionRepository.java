package org.example.application.port;

import org.example.domain.entity.Session;

import java.util.Optional;

public interface SessionRepository {
    Optional<Session> findById(Long sessionId);
    void save(Session session);
    Optional<Session> findByUserIdAndStationId(Long userId, Long stationId);
}
