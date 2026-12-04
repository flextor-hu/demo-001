package com.aldisued.iot.monitoring.repository;

import com.aldisued.iot.monitoring.entity.SensorReading;
import com.aldisued.iot.monitoring.entity.SensorType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// TODO: SensorReading id type is Long, keep it in sync.
public interface SensorReadingRepository extends JpaRepository<SensorReading, String> {
  List<SensorReading> findBySensorTypeAndTimestampBetween(
      SensorType type,
      LocalDateTime from,
      LocalDateTime to);
  // TODO: combine the similar methods, with optional sorting, consider checking
  //  PostgreSQL capabilities to physically store and retrieve records sorted by
  //  timestamp. Keeping insertion order is also ok, sensor records are coming
  //  sequentially.
  List<SensorReading> findBySensorTypeAndTimestampBetweenOrderByTimestampAsc(
      SensorType type,
      LocalDateTime from,
      LocalDateTime to);
}
