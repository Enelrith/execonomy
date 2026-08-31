package com.enelrith.execonomy.finance.statistics;

import com.enelrith.execonomy.finance.statistics.dto.MonthlyStatisticsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @Operation(description = "Calculates monthly statistics for a bank account belonging to the authenticated user")
    @ApiResponse(responseCode = "200", description = "Monthly statistics calculated")
    @ApiResponse(responseCode = "400", description = "Invalid month or timezone parameter")
    @ApiResponse(responseCode = "401", description = "The user is not authenticated")
    @ApiResponse(responseCode = "404", description = "Bank account not found")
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
