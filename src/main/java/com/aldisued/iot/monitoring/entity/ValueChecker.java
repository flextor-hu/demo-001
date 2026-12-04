package com.aldisued.iot.monitoring.entity;

import java.util.Locale;

interface ValueChecker {
  boolean isCritical(double value);

  String getAlertMessage(double value);

  // TODO: revise system-wide locale settings (numbers, timestamps (timezones))
  default String format(String str, Object... values) {
    return String.format(Locale.ROOT, str, values);
  }
}
