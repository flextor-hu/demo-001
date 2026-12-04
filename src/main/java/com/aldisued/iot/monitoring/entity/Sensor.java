package com.aldisued.iot.monitoring.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Table(name = "sensors")
@Entity
public class Sensor {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private SensorType type;

  @OneToMany(mappedBy = "sensor", cascade = CascadeType.ALL)
  @JsonIgnore
  private List<SensorReading> sensorReadings = new ArrayList<>();

  @OneToMany(mappedBy = "sensor", cascade = CascadeType.ALL)
  @JsonIgnore
  private List<Alert> alerts = new ArrayList<>();

  public Sensor() {}

  public Sensor(String name, SensorType type) {
    this.name = name;
    this.type = type;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public SensorType getType() {
    return type;
  }

  public void setType(SensorType type) {
    this.type = type;
  }

  public List<Alert> getAlerts() {
    return alerts;
  }

  public void setAlerts(List<Alert> alerts) {
    this.alerts.clear();
    if (alerts != null) {
      for (Alert alert : alerts) {
        alert.setSensor(this);
        this.alerts.add(alert);
      }
    }
  }

  public List<SensorReading> getSensorReadings() {
    return sensorReadings;
  }

  public void setSensorReadings(
      List<SensorReading> sensorReadings) {
    this.sensorReadings.clear();
    if (sensorReadings != null) {
      for (SensorReading sensorReading : sensorReadings) {
        sensorReading.setSensor(this);
        this.sensorReadings.add(sensorReading);
      }
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    // instanceof and the getter keep the comparison working for Hibernate proxies.
    if (!(o instanceof Sensor other)) {
      return false;
    }
    return id != null && id.equals(other.getId());
  }

  @Override
  public int hashCode() {
    return Sensor.class.hashCode();
  }
}
