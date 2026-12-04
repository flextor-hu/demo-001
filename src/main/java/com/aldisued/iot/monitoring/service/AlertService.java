package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.AlertDto;
import com.aldisued.iot.monitoring.entity.Alert;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.repository.AlertRepository;
import com.aldisued.iot.monitoring.repository.SensorRepository;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {

  private static final Logger LOG = LoggerFactory.getLogger(AlertService.class);
  private static final String TOPIC = "alerts";

  private final AlertRepository alertRepository;
  private final SensorRepository sensorRepository;
  private final KafkaTemplate<String, AlertDto> kafkaTemplate;

  public AlertService(AlertRepository alertRepository, SensorRepository sensorRepository,
      KafkaTemplate<String, AlertDto> kafkaTemplate) {
    this.alertRepository = alertRepository;
    this.sensorRepository = sensorRepository;
    this.kafkaTemplate = kafkaTemplate;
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
    // TODO(general): proper async message delivery or outbox must be used
    try {
      kafkaTemplate.send(TOPIC, alertDto);
    } catch (Exception ex) {
      // workaround
      LOG.warn("Alert for sensor {} not published to Kafka", alertDto.sensorId(), ex);
    }
    return alert;
  }

  // TODO(general): transactional(readonly) for query only db access methods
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
