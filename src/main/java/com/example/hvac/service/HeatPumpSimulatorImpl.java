package com.example.hvac.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HeatPumpSimulatorImpl implements HeatPumpService {

    @Autowired
    private NordPoolService nordPoolService;

    // Sākuma stāvoklis
    private double currentTemperature = 20.5;
    private double targetTemperature = 21.0;
    private final double ECO_TEMP = 19.0;
    private final double COMFORT_TEMP = 22.0;

    @Override
    public double getCurrentTemperature() {
        return currentTemperature;
    }

    @Override
    public void setTargetTemperature(double temp) {
        this.targetTemperature = temp;
    }

    @Override
    public double getPowerConsumption() {
        return currentTemperature < targetTemperature ? 2.0 : 0.1;
    }
}