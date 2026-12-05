package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.AlertDto;
import com.aldisued.iot.monitoring.dto.SensorReadingDto;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.entity.SensorReading;
import com.aldisued.iot.monitoring.entity.SensorType;
import com.aldisued.iot.monitoring.repository.SensorReadingRepository;
import com.aldisued.iot.monitoring.repository.SensorRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SensorReadingService {

  private final AlertService alertService;

  private final SensorReadingRepository sensorReadingRepository;
  private final SensorRepository sensorRepository;

  public SensorReadingService(
      AlertService alertService,
      SensorReadingRepository sensorReadingRepository,
      SensorRepository sensorRepository) {
    this.alertService = alertService;
    this.sensorReadingRepository = sensorReadingRepository;
    this.sensorRepository = sensorRepository;
  }

  @Transactional
  public SensorReading saveSensorReading(SensorReadingDto sensorReadingDto) {
    UUID sensorId = sensorReadingDto.sensorId();
    Optional<Sensor> sensor = sensorRepository.findById(sensorId);
    if (!sensor.isPresent()) {
      return null;
    }
    SensorReading sensorReading =
        new SensorReading(
            sensorReadingDto.value(),
            sensorReadingDto.timestamp(),
            sensor.get());
    sensorReadingRepository.save(sensorReading);
    SensorType sensorType = sensor.get().getType();
    if (sensorType.isCritical(sensorReadingDto.value())) {
      alertService.saveAlert(
          new AlertDto(
              sensorId,
              sensorType.getAlertMessage(sensorReadingDto.value()),
              sensorReadingDto.timestamp()));
    }
    return sensorReading;
  }

}
