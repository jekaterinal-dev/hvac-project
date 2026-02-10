package com.example.hvac.service;

public interface HeatPumpService {

    double getCurrentTemperature();
    void setTargetTemperature(double temp);
    double getPowerConsumption();
}
