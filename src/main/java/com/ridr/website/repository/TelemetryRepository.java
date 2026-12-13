package com.ridr.website.repository;

import com.ridr.website.model.TelemetryState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelemetryRepository extends JpaRepository<TelemetryState, Long> {
}
