package com.enelrith.execonomy.finance.statistics;

import com.enelrith.execonomy.finance.statistics.dto.MonthlyStatisticsDto;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.YearMonth;

@RestController
@Validated
@RequestMapping("/api/bank-accounts/{bankAccountId}/statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public ResponseEntity<MonthlyStatisticsDto> getMonthlyStatistics(
            @PathVariable Long bankAccountId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @RequestParam(defaultValue = "UTC") @Size(max = 64) String timezone,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(statisticsService.getMonthlyStatistics(
                bankAccountId, month, ZoneId.of(timezone), user.getUsername()));
    }
}
