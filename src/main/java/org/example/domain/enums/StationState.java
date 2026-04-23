package org.example.domain.enums;

public enum StationState {
    AVAILABLE("Disponible"),
    IN_USE("En cours d'utilisation"),
    OUT_OF_ORDER("En panne");

    private final String label;

    StationState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
