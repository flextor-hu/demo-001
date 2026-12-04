package com.aldisued.iot.monitoring.controller;

import com.aldisued.iot.monitoring.dto.SensorReadingDto;
import com.aldisued.iot.monitoring.entity.SensorReading;
import com.aldisued.iot.monitoring.service.SensorReadingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sensor-readings")
public class SensorReadingController {

  private final SensorReadingService sensorReadingService;

  public SensorReadingController(SensorReadingService sensorReadingService) {
    this.sensorReadingService = sensorReadingService;
  }

  // TODO(general): use separated ...RequestDto and ...ResponseDto for input/output,
  //   perform entity vs dto mapping in Service layer (via helpers, e.g. via MapStruct),
  //   use early jakarta validations for input,
  //   check and handle null return values and unhandled exceptions as CONSISTENT http errors
  //     (spring.mvc.problemdetails.enabled=true + ProblemDetail class)
  // TODO(quickfix): return SensorReadingDto or @JsonIgnore in Sensor entity (see AGENTS.md)
  // TODO: map null to http 404.
  @PostMapping
  public SensorReading saveSensorReading(@RequestBody SensorReadingDto sensorReadingDto) {
    return sensorReadingService.saveSensorReading(sensorReadingDto);
  }
}
