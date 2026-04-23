package org.example.domain.enums;

public enum StationException {
    STATION_NOT_FOUND("La station n'a pas été trouvée"),
    STATION_NOT_AVAILABLE("La borne n'est pas disponible"),
    STATION_IN_USE("La borne est actuellement en utilisation"),
    STATION_OUT_OF_ORDER("La borne est en panne");
    private final String message;

    StationException(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}

