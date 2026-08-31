package com.enelrith.execonomy.finance.statistics.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthlyStatisticsDto(YearMonth month, BigDecimal income, BigDecimal expenses,
                                   BigDecimal net, List<CategorySpendingDto> categories) {
}
