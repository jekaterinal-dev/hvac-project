package com.example.hvac.controller;

import com.example.hvac.dto.ForecastDTO;
import com.example.hvac.model.FeedbackEntity;
import com.example.hvac.model.PriceEntity;
import com.example.hvac.repository.FeedbackRepository;
import com.example.hvac.repository.OptimizationLogRepository;
import com.example.hvac.repository.PriceRepository;
import com.example.hvac.service.HeatPumpService;
import com.example.hvac.service.OptimizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class WebController {

    @Autowired
    private OptimizationService optimizationService;
    @Autowired
    private HeatPumpService heatPumpService;
    @Autowired
    private PriceRepository priceRepository;
    @Autowired
    private OptimizationLogRepository logRepository;
    @Autowired
    private FeedbackRepository feedbackRepository;

    @GetMapping("/")
    public String index(Model model) {
        double currentPrice = optimizationService.getLastPrice();
        double avgPrice = optimizationService.getLastAvg();

        List<PriceEntity> allPrices = priceRepository.findAllByOrderByTimestampAsc();

        LocalDateTime visualStart = LocalDateTime.now();

        List<ForecastDTO> forecast = allPrices.stream()
                .filter(p -> p.getTimestamp().isAfter(visualStart))
                .limit(96)
                .map(p -> {
                    String rawDecision = optimizationService.determineDecision(p.getPrice(), avgPrice);
                    double temp = optimizationService.determineTargetTemp(p.getPrice(), avgPrice);
                    String mode;
                    if (rawDecision.contains("Taupība")) {
                        mode = "⚠ Taupības režīms";
                    } else if (rawDecision.contains("Akumulējam")) {
                        mode = "Akumulējam";
                    } else {
                        mode = "Standarta cena";
                    }
                    return new ForecastDTO(p.getTimestamp(), p.getPrice(), mode, temp);
                })
                .collect(Collectors.toList());

        if (forecast.isEmpty()) {
            forecast = allPrices.stream()
                    .skip(Math.max(0, allPrices.size() - 24))
                    .map(p -> new ForecastDTO(p.getTimestamp(), p.getPrice(), "DATU TRŪKUMS", 21.0))
                    .collect(Collectors.toList());
        }

        model.addAttribute("forecast", forecast);
        model.addAttribute("currentPrice", currentPrice);
        model.addAttribute("avgPrice", avgPrice);
        model.addAttribute("decision", optimizationService.getLastDecision());
        model.addAttribute("targetTemp", optimizationService.getLastTargetTemp());
        model.addAttribute("currentTemp", heatPumpService.getCurrentTemperature());
        model.addAttribute("totalSavingsDay", optimizationService.getTotalSavingsDay());
        model.addAttribute("lastUpdate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        model.addAttribute("optimizationHistory", logRepository.findTop15ByOrderByTimestampDesc());
        model.addAttribute("feedbacks", feedbackRepository.findAllByOrderByTimestampDesc());


        List<String> labels = forecast.stream()
                .map(f -> f.getTime().format(DateTimeFormatter.ofPattern("HH:mm")))
                .collect(Collectors.toList());
        List<Double> data = forecast.stream()
                .map(ForecastDTO::getPrice)
                .collect(Collectors.toList());

        model.addAttribute("chartLabels", labels);
        model.addAttribute("chartData", data);

        return "index";
    }

    @PostMapping("/feedback")
    public String saveFeedback(@RequestParam("rating") String rating) {
        FeedbackEntity feedback = new FeedbackEntity();
        feedback.setRating(rating);
        feedback.setTimestamp(LocalDateTime.now());
        feedbackRepository.save(feedback);
        return "redirect:/";
    }
}
