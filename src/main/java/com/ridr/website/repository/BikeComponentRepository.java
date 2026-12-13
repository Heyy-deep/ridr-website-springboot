package com.ridr.website.repository;

import com.ridr.website.model.BikeComponent;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BikeComponentRepository extends JpaRepository<BikeComponent, Long> {
    Optional<BikeComponent> findByComponentKey(String componentKey);
}
