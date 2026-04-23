package org.example.application.port;

import org.example.domain.entity.Station;

import java.util.Optional;

public interface StationRepository {
    Optional<Station> findById(Long stationId);
    void save(Station station);

}
