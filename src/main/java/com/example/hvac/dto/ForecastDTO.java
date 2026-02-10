package com.example.hvac.dto;

import java.time.LocalDateTime;

public class ForecastDTO {

    private LocalDateTime time;
    private double price;
    private String mode;
    private double temp;

    public ForecastDTO(LocalDateTime time, double price, String mode, double temp) {
        this.time = time;
        this.price = price;
        this.mode = mode;
        this.temp = temp;
    }

    public LocalDateTime getTime() { return time; }
    public double getPrice() { return price; }
    public String getMode() { return mode; }
    public double getTemp() { return temp; }
}
