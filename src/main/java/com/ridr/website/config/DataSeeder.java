package com.ridr.website.config;

import com.ridr.website.model.BikeComponent;
import com.ridr.website.model.TelemetryState;
import com.ridr.website.repository.BikeComponentRepository;
import com.ridr.website.repository.TelemetryRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final TelemetryRepository telemetryRepo;
    private final BikeComponentRepository componentRepo;

    public DataSeeder(TelemetryRepository telemetryRepo, BikeComponentRepository componentRepo) {
        this.telemetryRepo = telemetryRepo;
        this.componentRepo = componentRepo;
    }

    @Override
    public void run(String... args) {
        // Seed default Himalayan 450 telemetry and garage wear items on first boot
        if (telemetryRepo.count() == 0) {
            telemetryRepo.save(new TelemetryState(
                    "FURY", "Himalayan 450", 2670.0, 100, 24.0, 288, false
            ));
        }

        if (componentRepo.count() == 0) {
            componentRepo.saveAll(List.of(
                    new BikeComponent("engine-oil", "Engine Oil", 2670, 47),
                    new BikeComponent("chain-sprocket", "Chain & Sprocket", 2670, 0),
                    new BikeComponent("brake-pads", "Brake Pads", 2670, 33),
                    new BikeComponent("tires", "Tires", 2670, 67)
            ));
        }
    }
}
