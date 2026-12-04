package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.AlertDto;

public record AlertCreatedEvent(AlertDto alertDto) {
}
