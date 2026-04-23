package org.example.application.spies;

import org.example.application.port.SessionRepository;
import org.example.domain.entity.Session;

import java.util.Optional;

public class SessionRepositorySpy implements SessionRepository{
    public Session saveArg;
    public boolean saveWasCalled = false;

    @Override
    public Optional<Session> findById(Long sessionId) {
        return Optional.empty();
    }

    @Override
    public void save(Session session) {
        this.saveWasCalled = true;
        this.saveArg = session;
    }

    @Override
    public Optional<Session> findByUserIdAndStationId(Long userId, Long stationId) {
        return Optional.empty();
    }
    }
