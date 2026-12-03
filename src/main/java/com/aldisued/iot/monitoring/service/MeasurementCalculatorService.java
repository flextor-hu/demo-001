package com.aldisued.iot.monitoring.service;


import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MeasurementCalculatorService {

  public List<Double> filterByAverageDeviation(List<Double> values, Double deviation) {
    if (deviation == null || deviation < 0.0 || deviation > 1.0) {
      throw new IllegalArgumentException("deviation must be between 0.0 and 1.0");
    }
    Double average = 0.0;
    for (Double value : values) {
      average += value;
    }
    average /= values.size();
    List<Double> results = new ArrayList<>(values);
    for (int i = results.size() - 1; i >= 0; i--) {
      if (Math.abs(results.get(i) - average) / average > deviation) {
        results.remove(i);
      }
    }
    return results;
  }

}
