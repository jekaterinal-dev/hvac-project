package com.example.hvac.service;

import com.example.hvac.model.OptimizationLog;
import com.example.hvac.repository.OptimizationLogRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * OptimizationService is the core of the system.
 * It integrates market data with user preferences to compute the most
 * cost-effective heating strategy.
 */
@Service
public class OptimizationService {

    @Autowired
    private NordPoolService nordPoolService;
    @Autowired
    private HeatPumpService heatPumpService;
    @Autowired
    private OptimizationLogRepository logRepository;

    private String lastDecision = "Waiting for first cycle...";
    private double lastTargetTemp = 21.0;

    @PostConstruct
    public void init() {
        refreshValues();
    }

    /**
     * Triggered on application startup to ensure data continuity for AI.
     */
    @EventListener(org.springframework.boot.context.event.ApplicationStartedEvent.class)
    public void onStart() {
        System.out.println("System started. Checking for missing data gaps...");
        backfillMissingLogs();
        optimizeHeating();
    }

    /**
     * Core optimization cycle running every 15 minutes.
     */
    @Scheduled(cron = "0 0/15 * * * *")
    public void optimizeHeating() {
        double current = nordPoolService.getCurrentPrice();
        double avg = nordPoolService.getDailyAverage();

        this.lastDecision = determineDecision(current, avg);
        this.lastTargetTemp = determineTargetTemp(current, avg);

        heatPumpService.setTargetTemperature(this.lastTargetTemp);

        OptimizationLog log = new OptimizationLog();
        log.setTimestamp(LocalDateTime.now());
        log.setPrice(current);
        log.setAvgPrice(avg);
        log.setDecision(this.lastDecision);
        log.setTargetTemp(this.lastTargetTemp);
        logRepository.save(log);
    }

    /**
     * Logic to determine the heating mode based on price thresholds.
     * TODO: Future AI integration will replace these static 0.93 and 1.07 thresholds.
     */
    public String determineDecision(double currentPrice, double averagePrice) {
        if (currentPrice > averagePrice * 1.07) return "AUGSTA CENA: Taupība";
        if (currentPrice < averagePrice * 0.93) return "ZEMA CENA: Akumulējam";
        return "NORMĀLA CENA: Komforts";
    }

    public double determineTargetTemp(double currentPrice, double averagePrice) {
        String decision = determineDecision(currentPrice, averagePrice);
        if (decision.contains("Akumulējam")) return 23.0;
        if (decision.contains("Taupība")) return 19.0;
        return 21.0;
    }

    private void refreshValues() {
        OptimizationLog lastLog = logRepository.findTopByOrderByTimestampDesc();
        if (lastLog != null) {
            this.lastDecision = lastLog.getDecision();
            this.lastTargetTemp = lastLog.getTargetTemp();
        }
    }

    /**
     * Fills in missing log entries between the last recorded log and now.
     * This ensures continuous data for AI training even if the app was offline.
     */
    public void backfillMissingLogs() {
        OptimizationLog lastLog = logRepository.findTopByOrderByTimestampDesc();

        if (lastLog == null) {
            System.out.println("Database is empty, skipping backfill.");
            return;
        }

        LocalDateTime lastTime = lastLog.getTimestamp();
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MINUTES);

        System.out.println("Last record found at: " + lastTime);

        while (lastTime.isBefore(currentTime.minusMinutes(15))) {
            lastTime = lastTime.plusMinutes(15);

            double priceAtThatTime = nordPoolService.getPriceForDateTime(lastTime);
            double dailyAvg = nordPoolService.getDailyAverage();

            String decision = determineDecision(priceAtThatTime, dailyAvg);
            double targetTemp = determineTargetTemp(priceAtThatTime, dailyAvg);

            OptimizationLog historicalLog = new OptimizationLog();
            historicalLog.setTimestamp(lastTime);
            historicalLog.setPrice(priceAtThatTime);
            historicalLog.setAvgPrice(dailyAvg);
            historicalLog.setDecision(decision);
            historicalLog.setTargetTemp(targetTemp);

            logRepository.save(historicalLog);
            System.out.println("Backfilled missing log for: " + lastTime);
        }
    }

    public double getLastPrice() {
        return nordPoolService.getCurrentPrice();
    }

    public double getLastAvg() {
        return nordPoolService.getDailyAverage();
    }

    public String getLastDecision() {
        OptimizationLog lastLog = logRepository.findTopByOrderByTimestampDesc();
        return (lastLog != null) ? lastLog.getDecision() : this.lastDecision;
    }

    public double getLastTargetTemp() {
        OptimizationLog lastLog = logRepository.findTopByOrderByTimestampDesc();
        return (lastLog != null) ? lastLog.getTargetTemp() : this.lastTargetTemp;
    }

    /**
     * Calculates estimated daily savings based on avoided costs during high-price periods.
     */
    public double getTotalSavingsDay() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        List<OptimizationLog> todaysLogs = logRepository.findAllByTimestampAfter(startOfDay);

        double total = 0.0;
        double fixedPriceKwh = 0.22;

        for (OptimizationLog log : todaysLogs) {
            double currentKwhPrice = log.getPrice() / 1000.0;

            double diff = fixedPriceKwh - currentKwhPrice;

            if (diff > 0) {
                total += diff * 0.5;
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }
}