package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.entity.SensorReading;
import com.aldisued.iot.monitoring.entity.SensorType;
import com.aldisued.iot.monitoring.repository.SensorReadingRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class MeasurementService {

  private final SensorReadingRepository sensorReadingRepository;

  public MeasurementService(SensorReadingRepository sensorReadingRepository) {
    this.sensorReadingRepository = sensorReadingRepository;
  }

  // TODO(general): transactional(readonly) for query only db access methods
  public List<Double> getMeasurementValuesBySensorType(SensorType sensorType, LocalDateTime from,
      LocalDateTime to) {
    List<SensorReading> sensorReadings = sensorReadingRepository
        .findBySensorTypeAndTimestampBetweenOrderByTimestampAsc(sensorType, from, to);
    List<Double> values = new ArrayList<>();
    for (SensorReading sensorReading : sensorReadings) {
      values.add(sensorReading.getValue());
    }
    return values;
  }

  // TODO(general): transactional(readonly) for query only db access methods
  public Optional<Double> getAverageTemperature(LocalDateTime from, LocalDateTime to) {
    List<SensorReading> sensorReadings = sensorReadingRepository
        .findBySensorTypeAndTimestampBetween(SensorType.TEMPERATURE, from, to);
    if (!sensorReadings.isEmpty()) {
      Double avg = 0.0;
      for (SensorReading sensorReading : sensorReadings) {
        avg += sensorReading.getValue();
      }
      return Optional.of(avg / sensorReadings.size());
    }
    return Optional.empty();
  }
}
