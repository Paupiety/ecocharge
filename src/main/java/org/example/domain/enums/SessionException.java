package org.example.domain.enums;

public enum SessionException {
    SESSION_NOT_FOUND("Aucune session active trouvée pour cet utilisateur et cette station.");
    private String message;

    SessionException(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
