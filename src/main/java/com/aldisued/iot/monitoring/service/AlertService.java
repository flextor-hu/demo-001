package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.AlertDto;
import com.aldisued.iot.monitoring.entity.Alert;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.repository.AlertRepository;
import com.aldisued.iot.monitoring.repository.SensorRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {

  private static final String TOPIC = "alerts";

  private final AlertRepository alertRepository;
  private final SensorRepository sensorRepository;
  private final KafkaTemplate<String, AlertDto> kafkaTemplate;

  private final ApplicationEventPublisher events;

  public AlertService(AlertRepository alertRepository, SensorRepository sensorRepository,
      KafkaTemplate<String, AlertDto> kafkaTemplate, ApplicationEventPublisher events) {
    this.alertRepository = alertRepository;
    this.sensorRepository = sensorRepository;
    this.kafkaTemplate = kafkaTemplate;
    this.events = events;
  }

  @Transactional
  public Alert saveAlert(AlertDto alertDto) {
    Optional<Sensor> sensor = sensorRepository.findById(alertDto.sensorId());
    if (!sensor.isPresent()) {
      return null;
    }
    Alert alert =
        new Alert(
            alertDto.message(),
            alertDto.timestamp(),
            sensor.get());
    alertRepository.save(alert);
    events.publishEvent(new AlertCreatedEvent(alertDto));
    return alert;
  }

  @ApplicationModuleListener
  void on(AlertCreatedEvent event) {
    kafkaTemplate.send(TOPIC, event.alertDto()).join();
  }

  @Transactional(readOnly = true)
  public AlertDto findLastAlertBySensorId(UUID sensorId) {
    Optional<Alert> latestAlert = alertRepository.findFirstBySensorId(
        sensorId,
        Sort.by(Sort.Direction.DESC, "timestamp"));
    if (!latestAlert.isPresent()) {
      return null;
    }
    return new AlertDto(
        latestAlert.get().getSensor().getId(),
        latestAlert.get().getMessage(),
        latestAlert.get().getTimestamp());
  }
}
