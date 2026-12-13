package com.ridr.website.service;

import com.ridr.website.model.TelemetryState;
import com.ridr.website.repository.TelemetryRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TelemetryService {

    private static final double FULL_TANK_RANGE_KM = 288.0;
    private static final double BASE_MILEAGE = 24.0;

    private final TelemetryRepository telemetryRepo;

    public TelemetryService(TelemetryRepository telemetryRepo) {
        this.telemetryRepo = telemetryRepo;
    }

    @Transactional
    public TelemetryState getOrCreateState() {
        return telemetryRepo.findAll().stream()
                .findFirst()
                .orElseGet(() -> telemetryRepo.save(new TelemetryState(
                        "FURY", "Himalayan 450", 2670.0, 100, BASE_MILEAGE, 288, false
                )));
    }

    @Transactional
    public TelemetryState toggleRide(Boolean forceState) {
        TelemetryState state = getOrCreateState();
        boolean nextRiding = (forceState != null) ? forceState : !state.isRiding();

        // Auto-refuel if starting a new session on an empty tank
        if (nextRiding && state.getFuelLevel() <= 0) {
            state.setFuelLevel(100);
            state.setMileageKmpl(BASE_MILEAGE);
            state.setEstRangeKm((int) FULL_TANK_RANGE_KM);
        }

        state.setRiding(nextRiding);
        state.setUpdatedAt(Instant.now());
        return telemetryRepo.save(state);
    }

    @Transactional
    public TelemetryState refuel() {
        TelemetryState state = getOrCreateState();
        state.setFuelLevel(100);
        state.setMileageKmpl(BASE_MILEAGE);
        state.setEstRangeKm((int) FULL_TANK_RANGE_KM);
        state.setUpdatedAt(Instant.now());
        return telemetryRepo.save(state);
    }

    @Transactional
    public TelemetryState tick() {
        TelemetryState state = getOrCreateState();
        if (!state.isRiding()) {
            return state;
        }
        if (state.getFuelLevel() <= 0) {
            state.setRiding(false);
            state.setEstRangeKm(0);
            state.setUpdatedAt(Instant.now());
            return telemetryRepo.save(state);
        }

        double nextOdo = Math.round((state.getOdometerKm() + 0.2) * 10.0) / 10.0;
        int fuel = state.getFuelLevel();
        if (Math.random() > 0.5) {
            fuel = Math.max(0, fuel - 1);
        }

        double mileage = Math.round((23.5 + Math.random() * 1.5) * 10.0) / 10.0;
        int range = (int) Math.max(0, Math.round((fuel / 100.0) * FULL_TANK_RANGE_KM * (mileage / BASE_MILEAGE)));

        state.setOdometerKm(nextOdo);
        state.setFuelLevel(fuel);
        state.setMileageKmpl(mileage);
        state.setEstRangeKm(range);
        if (fuel == 0) {
            state.setRiding(false);
        }
        state.setUpdatedAt(Instant.now());

        return telemetryRepo.save(state);
    }
}
