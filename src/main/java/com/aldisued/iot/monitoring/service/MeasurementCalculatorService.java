package com.aldisued.iot.monitoring.service;


import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MeasurementCalculatorService {

  public List<Double> filterByAverageDeviation(List<Double> values, Double deviation) {
    if (values == null) {
      throw new IllegalArgumentException("invalid value list");
    }
    if (deviation == null || !(deviation >= 0.0 && deviation <= 1.0)) {
      throw new IllegalArgumentException("deviation must be between 0.0 and 1.0");
    }
    // TODO: there is an average calculation in MeasurementService, move to helper class
    Double average = 0.0;
    for (Double value : values) {
      if (value == null) {
        throw new IllegalArgumentException("value list contains null");
      }
      average += value;
    }
    List<Double> results = new ArrayList<>(values);
    if (!values.isEmpty()) {
      average /= values.size();
      // workaround for zero average: deviation is used as tolerance
      double tolerance = Math.abs(average) < 1e-6 ? deviation : deviation * Math.abs(average);
      for (int i = results.size() - 1; i >= 0; i--) {
        if (Math.abs(results.get(i) - average) > tolerance) {
          results.remove(i);
        }
      }
    }
    return results;
  }

}
