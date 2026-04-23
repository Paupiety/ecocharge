package org.example.application.spies;

import org.example.application.port.StationRepository;
import org.example.domain.entity.Station;

import java.util.Optional;


public class StationRepositorySpy implements StationRepository {
    public Station findByIdArg;
    public Station findByIdReturn;
    public Station saveArg;
    public boolean saveWasCalled = false;
    public boolean findByIdWasCalled = false;

    @Override
    public Optional<Station> findById(Long stationId) {
        this.findByIdWasCalled = true;
        this.findByIdArg = new Station();
        this.findByIdArg.setId(stationId);
        return Optional.ofNullable(findByIdReturn);
    }

    @Override
    public void save(Station station) {
        this.saveWasCalled = true;
        this.saveArg = station;
    }
}
