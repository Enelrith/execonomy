package com.enelrith.execonomy.finance.transaction;

import java.math.BigDecimal;

public interface CategoryTotalProjection {
    TransactionCategory getCategory();
    BigDecimal getTotal();
}
