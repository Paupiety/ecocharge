package org.example.domain.entity;

import org.example.domain.enums.StationState;

public class Station {
    Long id;
    int powerInKW;
    StationState state;

    public Station(Long id, int powerInKW) {
        this.id = id;
        this.powerInKW = powerInKW;
    }

    public Station() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getPowerInKW() {
        return powerInKW;
    }

    public void setPowerInKW(int powerInKW) {
        this.powerInKW = powerInKW;
    }

    public StationState getState() {
        return state;
    }

    public void setState(StationState state) {
        this.state = state;
    }
}
