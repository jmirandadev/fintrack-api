package com.fintrack.infrastructure.persistence.mapper;

import com.fintrack.domain.model.Budget;
import com.fintrack.infrastructure.persistence.entity.BudgetEntity;
import org.springframework.stereotype.Component;

@Component
public class BudgetPersistenceMapper {

    public Budget toDomain(BudgetEntity entity) {
        if (entity == null) return null;
        Budget budget = new Budget();
        budget.setId(entity.getId());
        budget.setUserId(entity.getUserId());
        budget.setCategoryId(entity.getCategory() != null ? entity.getCategory().getId() : null);
        budget.setLimitAmount(entity.getLimitAmount());
        budget.setCurrency(entity.getCurrency());
        budget.setMonth(entity.getMonth());
        budget.setYear(entity.getYear());
        budget.setAlertSent(entity.isAlertSent());
        budget.setCreatedAt(entity.getCreatedAt());
        budget.setUpdatedAt(entity.getUpdatedAt());
        return budget;
    }

    public BudgetEntity toEntity(Budget budget) {
        if (budget == null) return null;
        BudgetEntity entity = new BudgetEntity();
        entity.setId(budget.getId());
        entity.setUserId(budget.getUserId());
        entity.setLimitAmount(budget.getLimitAmount());
        entity.setCurrency(budget.getCurrency());
        entity.setMonth(budget.getMonth());
        entity.setYear(budget.getYear());
        entity.setAlertSent(budget.isAlertSent());
        return entity;
    }
}