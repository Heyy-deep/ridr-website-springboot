package com.ridr.website.controller;

import com.ridr.website.model.BikeComponent;
import com.ridr.website.service.GarageService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/garage")
public class GarageController {

    private final GarageService garageService;

    public GarageController(GarageService garageService) {
        this.garageService = garageService;
    }

    @GetMapping
    public List<BikeComponent> listComponents() {
        return garageService.listComponents();
    }

    @PostMapping("/{componentKey}/service")
    public BikeComponent markServiced(@PathVariable String componentKey) {
        return garageService.markServiced(componentKey);
    }
}
