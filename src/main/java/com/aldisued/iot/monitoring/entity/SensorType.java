package com.aldisued.iot.monitoring.entity;

// TODO: handle number formatting issues (rounding)
public enum SensorType implements ValueChecker {
  ATMOSPHERIC_PRESSURE {
    @Override
    public boolean isCritical(double value) {
      return value < 950.0 || value > 1050.0;
    }

    @Override
    public String getAlertMessage(double value) {
      return format("Pressure out of range: %.1f", value);
    }
  },
  TEMPERATURE {
    @Override
    public boolean isCritical(double value) {
      return value < -20.0 || value > 40.0;
    }

    @Override
    public String getAlertMessage(double value) {
      return format("Temperature out of range: %.1f", value);
    }
  },
  HUMIDITY {
    @Override
    public boolean isCritical(double value) {
      return value > 90.0;
    }

    @Override
    public String getAlertMessage(double value) {
      return format("Humidity too high: %.1f", value);
    }
  }
}
