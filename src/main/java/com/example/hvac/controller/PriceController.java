package com.example.hvac.controller;

import com.example.hvac.model.PriceEntity;
import com.example.hvac.repository.PriceRepository;
import com.example.hvac.service.NordPoolService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PriceController {

    private final NordPoolService nordPoolService;
    private final PriceRepository priceRepository;

    public PriceController(NordPoolService nordPoolService, PriceRepository priceRepository) {
        this.nordPoolService = nordPoolService;
        this.priceRepository = priceRepository;
    }

    @GetMapping("/prices")
    public List<PriceEntity> showPrices() {
        nordPoolService.getAndSavePrices();

        return priceRepository.findAll();
    }

    @GetMapping("/db-content")
    public List<PriceEntity> getDbContent() {
        return priceRepository.findAll();
    }
}