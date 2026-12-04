package com.aldisued.iot.monitoring.repository;

import com.aldisued.iot.monitoring.entity.Alert;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

// TODO: Alert id type is Long, keep it in sync.
public interface AlertRepository extends JpaRepository<Alert, String> {
  Optional<Alert> findFirstBySensorId(UUID sensorId, Sort sort);
}
