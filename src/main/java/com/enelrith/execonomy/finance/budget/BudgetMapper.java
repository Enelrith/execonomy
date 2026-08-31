package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.finance.budget.dto.BudgetDto;

public class BudgetMapper {

    private BudgetMapper() {}

    public static BudgetDto toBudgetDto(Budget budget) {
        if (budget == null) return null;

        return new BudgetDto(budget.getId(), budget.getMonth(), budget.getCategory(), budget.getAmount());
    }
}
