package com.aldisued.iot.monitoring.entity;

import java.util.Locale;

interface ValueChecker {
  boolean isCritical(double value);

  String getAlertMessage(double value);

  default String format(String str, Object... values) {
    return String.format(Locale.ROOT, str, values);
  }
}
