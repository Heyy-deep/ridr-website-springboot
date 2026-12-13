package com.ridr.website.controller;

import com.ridr.website.model.TelemetryState;
import com.ridr.website.service.TelemetryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @GetMapping
    public TelemetryState getState() {
        return telemetryService.getOrCreateState();
    }

    @PostMapping("/ride/toggle")
    public TelemetryState toggleRide(@RequestParam(required = false) Boolean riding) {
        return telemetryService.toggleRide(riding);
    }

    @PostMapping("/refuel")
    public TelemetryState refuel() {
        return telemetryService.refuel();
    }

    @PostMapping("/tick")
    public TelemetryState tick() {
        return telemetryService.tick();
    }
}
