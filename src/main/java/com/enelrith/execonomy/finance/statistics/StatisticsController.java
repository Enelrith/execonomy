package com.enelrith.execonomy.finance.statistics;

import com.enelrith.execonomy.finance.statistics.dto.MonthlyStatisticsDto;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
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
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(statisticsService.getMonthlyStatistics(
                bankAccountId, month, user.getUsername()));
    }
}
