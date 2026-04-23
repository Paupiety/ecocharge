package org.example.application.port;

import org.example.application.dto.request.StartSessionRequest;
import org.example.application.dto.response.StartSessionResult;

import java.util.Optional;

public interface CharginSessionUseCase {
    Optional<StartSessionResult> startSession(StartSessionRequest request);
}
