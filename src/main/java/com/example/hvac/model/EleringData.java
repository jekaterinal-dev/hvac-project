package com.example.hvac.model;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class EleringData {

    private boolean success;
    private Map<String, List<Price>> data;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public Map<String, List<Price>> getData() { return data; }
    public void setData(Map<String, List<Price>> data) { this.data = data; }

    public static class Price {
        private long timestamp;
        private double price;

        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }

}
