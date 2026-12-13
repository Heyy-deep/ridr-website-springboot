package com.ridr.website.service;

import com.ridr.website.dto.CoachResponse;
import com.ridr.website.model.BikeComponent;
import com.ridr.website.model.TelemetryState;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CoachService {

    private final TelemetryService telemetryService;
    private final GarageService garageService;

    public CoachService(TelemetryService telemetryService, GarageService garageService) {
        this.telemetryService = telemetryService;
        this.garageService = garageService;
    }

    public CoachResponse ask(String question) {
        TelemetryState state = telemetryService.getOrCreateState();
        String q = question.toLowerCase();

        String reply;
        if (q.contains("fuel") || q.contains("range") || q.contains("mileage")) {
            reply = String.format("%s (%s) has %d%% fuel left (~%d km range at %.1f km/L).",
                    state.getBikeName(), state.getBikeModel(),
                    state.getFuelLevel(), state.getEstRangeKm(), state.getMileageKmpl());
        } else if (q.contains("service") || q.contains("chain") || q.contains("oil") || q.contains("garage")) {
            List<BikeComponent> due = garageService.listComponents().stream()
                    .filter(c -> c.getLifePercent() <= 35)
                    .toList();
            if (due.isEmpty()) {
                reply = "All components on " + state.getBikeName() + " look healthy.";
            } else {
                String names = String.join(", ", due.stream().map(BikeComponent::getName).toList());
                reply = "Check soon: " + names + ". Log service in Bike Garage once replaced.";
            }
        } else if (q.contains("lean") || q.contains("corner")) {
            reply = "Max lean angle: 42° Left (Turn 4), 39° Right (Turn 7). Open throttle 10% earlier on exit.";
        } else {
            reply = String.format("%s is at %.1f km odometer with %d%% fuel (%d km range). Status: %s.",
                    state.getBikeName(), state.getOdometerKm(), state.getFuelLevel(),
                    state.getEstRangeKm(), state.isRiding() ? "ONGOING" : "STANDBY");
        }

        return new CoachResponse(question, reply, state.getBikeName(), state.getOdometerKm(), state.getFuelLevel());
    }
}
