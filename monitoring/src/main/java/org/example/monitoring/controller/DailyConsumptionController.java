package org.example.monitoring.controller;

import org.example.monitoring.dto.HourlyConsumptionDTO;
import org.example.monitoring.service.DailyConsumptionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/monitoring/consumption")
public class DailyConsumptionController {

    private final DailyConsumptionService dailyConsumptionService;

    public DailyConsumptionController(DailyConsumptionService dailyConsumptionService) {
        this.dailyConsumptionService = dailyConsumptionService;
    }

    @GetMapping("/daily")
    public List<HourlyConsumptionDTO> getDailyConsumption(
            @RequestParam Long deviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return dailyConsumptionService.getDailyConsumption(deviceId, date);
    }
}
