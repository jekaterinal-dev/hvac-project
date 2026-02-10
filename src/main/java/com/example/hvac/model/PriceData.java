package com.example.hvac.model;

import lombok.Data;

@Data
public class PriceData {

    private long timestamp;
    private double price;

    public String getStatus() {
        if (this.price < 50) return "ZEMA";
        if (this.price > 150) return "AUGSTA";
        return "NORMĀLA";
    }
}
