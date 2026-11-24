package org.example.monitoring.service;

import org.example.monitoring.dto.HourlyConsumptionDTO;
import org.example.monitoring.entity.HourlyConsumptionEntity;
import org.example.monitoring.repository.HourlyConsumptionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DailyConsumptionService {

    private final HourlyConsumptionRepository hourlyRepository;

    public DailyConsumptionService(HourlyConsumptionRepository hourlyRepository) {
        this.hourlyRepository = hourlyRepository;
    }

    public List<HourlyConsumptionDTO> getDailyConsumption(Long deviceId, LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        List<HourlyConsumptionEntity> records =
                hourlyRepository
                        .findByDeviceIdAndHourStartGreaterThanEqualAndHourStartLessThanOrderByHourStartAsc(
                                deviceId, start, end
                        );

        Map<LocalDateTime, HourlyConsumptionEntity> recordsByHour =
                records.stream().collect(Collectors.toMap(
                        HourlyConsumptionEntity::getHourStart,
                        Function.identity()
                ));

        List<HourlyConsumptionDTO> result = new ArrayList<>();

        for (int hour = 0; hour < 24; hour++) {

            LocalDateTime hourStart = start.plusHours(hour);

            HourlyConsumptionEntity record = recordsByHour.get(hourStart);

            double consumption = record != null
                    ? record.getTotalConsumption()
                    : 0.0;

            result.add(new HourlyConsumptionDTO(
                    String.format("%02d:00", hour),
                    consumption
            ));
        }

        return result;
    }
}
