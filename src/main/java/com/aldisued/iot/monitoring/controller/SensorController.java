package com.aldisued.iot.monitoring.controller;

import com.aldisued.iot.monitoring.dto.SensorDto;
import com.aldisued.iot.monitoring.dto.SensorResponseDto;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.service.SensorService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// TODO(general): use separated ...RequestDto and ...ResponseDto for input/output,
//   perform entity vs dto mapping in Service layer (via helpers, e.g. via MapStruct),
//   use early jakarta validations for input,
//   check and handle null return values and unhandled exceptions as CONSISTENT http errors
//     (spring.mvc.problemdetails.enabled=true + ProblemDetail class,
//     but @ControllerAdvice is still preferred)
@RestController
@RequestMapping("/sensors")
public class SensorController {

  private final SensorService sensorService;

  public SensorController(SensorService sensorService) {
    this.sensorService = sensorService;
  }

  @PostMapping
  public ResponseEntity<?> saveSensor(
      @Valid @RequestBody SensorDto sensorDto) {
    try {
      Sensor sensor = sensorService.saveSensor(sensorDto);
      return ResponseEntity.ok(
          new SensorResponseDto(
              sensor.getId(),
              sensor.getName(),
              sensor.getType()));
    } catch (DataIntegrityViolationException ex) {
      // TODO: we should narrow this generic branch (custom exception or checking its details)
      return ResponseEntity.of(
          ProblemDetail.forStatusAndDetail(
              HttpStatus.CONFLICT, "Sensor name already exists")).build();
    }
  }
}
