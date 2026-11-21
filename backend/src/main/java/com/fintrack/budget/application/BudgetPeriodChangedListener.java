package com.fintrack.budget.application;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.*;

@Component
public class BudgetPeriodChangedListener {
    private final BudgetService budgets;
    public BudgetPeriodChangedListener(BudgetService budgets){this.budgets=budgets;}
    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public void onBudgetPeriodChanged(BudgetPeriodChangedEvent event){
        budgets.evaluatePeriod(event.userId(),event.month());
    }
}
