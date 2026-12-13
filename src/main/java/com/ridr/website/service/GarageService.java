package com.ridr.website.service;

import com.ridr.website.model.BikeComponent;
import com.ridr.website.repository.BikeComponentRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GarageService {

    private final BikeComponentRepository componentRepo;

    public GarageService(BikeComponentRepository componentRepo) {
        this.componentRepo = componentRepo;
    }

    public List<BikeComponent> listComponents() {
        return componentRepo.findAll();
    }

    @Transactional
    public BikeComponent markServiced(String componentKey) {
        BikeComponent part = componentRepo.findByComponentKey(componentKey)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Component not found: " + componentKey
                ));
        part.setLifePercent(100);
        part.setKmSinceService(0);
        return componentRepo.save(part);
    }
}
