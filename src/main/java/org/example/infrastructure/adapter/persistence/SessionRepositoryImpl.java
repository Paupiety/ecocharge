package org.example.infrastructure.adapter.persistence;

import org.example.application.port.SessionRepository;
import org.example.domain.entity.Session;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SessionRepositoryImpl implements SessionRepository {
    private Map<Long, Session> sessions = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public Optional<Session> findById(Long sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    @Override
    public void save(Session session) {
        if (session.getId() == null) {
            session.setId(nextId++);
        }
        sessions.put(session.getId(), session);
        System.out.println("✅ Session sauvegardée : " + session.getId());
    }

    @Override
    public Optional<Session> findByUserIdAndStationId(Long userId, Long stationId) {
        return sessions.values().stream()
            .filter(s -> s.getUserId().equals(userId) && 
                        s.getStationId().equals(stationId) &&
                        s.getRealDurationMinutes() == null)  // Session active (pas terminée)
            .findFirst();
    }
}

