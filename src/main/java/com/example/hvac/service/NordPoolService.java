package com.example.hvac.service;

import com.example.hvac.model.EleringData;
import com.example.hvac.model.PriceEntity;
import com.example.hvac.repository.PriceRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NordPoolService {

    private final String API_URL = "https://dashboard.elering.ee/api/nps/price?column=lv";

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PriceRepository priceRepository;

    /**
     * Runs automatically when the application starts.
     */
    @PostConstruct
    public void init() {
        System.out.println("System: Initial data load on startup...");
        getAndSavePrices();
    }

    @Scheduled(cron = "0 0/15 * * * *")
    public void getAndSavePrices() {
        try {
            ZonedDateTime nowRiga = ZonedDateTime.now(ZoneId.of("Europe/Riga"));
            String startStr = nowRiga.minusDays(1).toLocalDate().atStartOfDay().toString() + ":00Z";
            String endStr = nowRiga.plusDays(1).toLocalDate().atTime(23, 59).toString() + ":00Z";

            String fullUrl = API_URL + "&start=" + startStr + "&end=" + endStr;
            System.out.println("Fetching prices from: " + fullUrl);

            EleringData response = restTemplate.getForObject(fullUrl, EleringData.class);

            if (response != null && response.getData() != null && response.getData().containsKey("lv")) {
                List<PriceEntity> prices = response.getData().get("lv").stream()
                        .map(d -> {
                            LocalDateTime ldt = LocalDateTime.ofInstant(
                                    Instant.ofEpochSecond(d.getTimestamp()),
                                    ZoneId.of("Europe/Riga")
                            );
                            return new PriceEntity(ldt, d.getPrice());
                        })
                        .collect(Collectors.toList());

                priceRepository.deleteAll();
                priceRepository.saveAll(prices);

                System.out.println("System: Successfully saved " + prices.size() + " price points to DB.");
            } else {
                System.out.println("Warning: API response is EMPTY or missing 'lv' column!");
            }
        } catch (Exception e) {
            System.err.println("Error fetching prices: " + e.getMessage());
        }
    }

    public double getPriceForDateTime(LocalDateTime dateTime) {
        return priceRepository.findFirstByTimestampBeforeOrderByTimestampDesc(dateTime)
                .map(PriceEntity::getPrice)
                .orElse(150.0);
    }

    public double getCurrentPrice() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Riga"));
        Optional<PriceEntity> price = priceRepository.findFirstByTimestampBeforeOrderByTimestampDesc(now);

        if (price.isPresent()) {
            return price.get().getPrice();
        }

        getAndSavePrices(); // Emergency fetch
        return priceRepository.findFirstByTimestampBeforeOrderByTimestampDesc(now)
                .map(PriceEntity::getPrice)
                .orElse(150.0);
    }

    public double getDailyAverage() {
        LocalDateTime startOfDay = LocalDate.now(ZoneId.of("Europe/Riga")).atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        List<PriceEntity> pricesToday = priceRepository.findAll().stream()
                .filter(p -> !p.getTimestamp().isBefore(startOfDay) && p.getTimestamp().isBefore(endOfDay))
                .collect(Collectors.toList());

        if (pricesToday.isEmpty()) return 150.0;

        return pricesToday.stream()
                .mapToDouble(PriceEntity::getPrice)
                .average()
                .orElse(150.0);
    }
}