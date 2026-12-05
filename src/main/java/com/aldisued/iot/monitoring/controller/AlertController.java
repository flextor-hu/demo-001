package com.aldisued.iot.monitoring.controller;

import com.aldisued.iot.monitoring.dto.AlertDto;
import com.aldisued.iot.monitoring.entity.Alert;
import com.aldisued.iot.monitoring.service.AlertService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// TODO(general): use separated ...RequestDto and ...ResponseDto for input/output,
//   perform entity vs dto mapping in Service layer (via helpers, e.g. via MapStruct),
//   use early jakarta validations for input,
//   check and handle null return values and unhandled exceptions as CONSISTENT http errors
//     (spring.mvc.problemdetails.enabled=true + ProblemDetail class,
//     but @ControllerAdvice is still preferred)
@RestController
@RequestMapping("/alerts")
public class AlertController {

  private final AlertService alertService;

  public AlertController(AlertService alertService) {
    this.alertService = alertService;
  }

  @GetMapping(path = "/latest")
  public ResponseEntity<?> getLatest(@RequestParam UUID sensorId) {
    AlertDto alertDto = alertService.findLastAlertBySensorId(sensorId);
    if (alertDto == null) {
      return ResponseEntity.of(
          ProblemDetail.forStatusAndDetail(
              HttpStatus.NOT_FOUND, "No alert found")).build();
    }
    return ResponseEntity.ok(alertDto);
  }

  @PostMapping
  public ResponseEntity<?> saveAlert(
      @Valid @RequestBody AlertDto alertDto) {
    Alert alert = alertService.saveAlert(alertDto);
    if (alert == null) {
      return ResponseEntity.of(
          ProblemDetail.forStatusAndDetail(
              HttpStatus.NOT_FOUND, "Sensor not found")).build();
    }
    return ResponseEntity.ok(
        new AlertDto(
            alert.getSensor().getId(),
            alert.getMessage(),
            alert.getTimestamp()));
  }
}
