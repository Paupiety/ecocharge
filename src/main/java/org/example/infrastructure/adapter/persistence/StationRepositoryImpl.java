package org.example.infrastructure.adapter.persistence;

import org.example.application.port.StationRepository;
import org.example.domain.entity.Station;
import org.example.domain.enums.StationState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class StationRepositoryImpl implements StationRepository {
    private Map<Long, Station> stations = new HashMap<>();

    public StationRepositoryImpl() {
        // Données simulées
        Station station1 = new Station(1L, 7);
        station1.setState(StationState.AVAILABLE);

        Station station2 = new Station(2L, 11);
        station2.setState(StationState.AVAILABLE);

        Station station3 = new Station(3L, 22);
        station3.setState(StationState.OUT_OF_ORDER);

        stations.put(1L, station1);
        stations.put(2L, station2);
        stations.put(3L, station3);
    }

    @Override
    public Optional<Station> findById(Long stationId) {
        return Optional.ofNullable(stations.get(stationId));
    }

    @Override
    public void save(Station station) {
        if (station.getId() == null) {
            throw new IllegalArgumentException("Station ID ne peut pas être null");
        }
        stations.put(station.getId(), station);
        System.out.println("✅ Station sauvegardée : " + station.getId());
    }
}

