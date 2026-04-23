package org.example.application.spies;

import org.example.application.port.NotificationPort;
import org.example.domain.entity.Session;

public class NotificationSpy implements NotificationPort {
    public Session notifySessionStartedArg;
    public Long notifySessionErrorUserIdArg;
    public String notifySessionErrorMessageArg;
    public boolean notifySessionStartedWasCalled = false;
    public boolean notifySessionErrorWasCalled = false;

    @Override
    public void notifySessionStarted(Session session) {
        this.notifySessionStartedWasCalled = true;
        this.notifySessionStartedArg = session;
    }

    @Override
    public void notifySessionEnded(Session session) {
        // Non implémenté pour ces tests
    }

    @Override
    public void notifySessionError(Long userId, String errorMessage) {
        this.notifySessionErrorWasCalled = true;
        this.notifySessionErrorUserIdArg = userId;
        this.notifySessionErrorMessageArg = errorMessage;
    }
}
