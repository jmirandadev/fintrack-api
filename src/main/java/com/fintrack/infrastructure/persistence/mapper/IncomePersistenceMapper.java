package com.fintrack.infrastructure.persistence.mapper;

import com.fintrack.domain.model.Income;
import com.fintrack.infrastructure.persistence.entity.IncomeEntity;
import org.springframework.stereotype.Component;

@Component
public class IncomePersistenceMapper {

    public Income toDomain(IncomeEntity entity) {
        if (entity == null) return null;
        Income income = new Income();
        income.setId(entity.getId());
        income.setUserId(entity.getUserId());
        income.setAmount(entity.getAmount());
        income.setCurrency(entity.getCurrency());
        income.setSourceType(Income.IncomeSource.valueOf(entity.getSourceType().name()));
        income.setIncomeDate(entity.getIncomeDate());
        income.setDescription(entity.getDescription());
        income.setCreatedAt(entity.getCreatedAt());
        income.setUpdatedAt(entity.getUpdatedAt());
        return income;
    }

    public IncomeEntity toEntity(Income income) {
        if (income == null) return null;
        IncomeEntity entity = new IncomeEntity();
        entity.setId(income.getId());
        entity.setUserId(income.getUserId());
        entity.setAmount(income.getAmount());
        entity.setCurrency(income.getCurrency());
        entity.setSourceType(IncomeEntity.SourceType.valueOf(income.getSourceType().name()));
        entity.setIncomeDate(income.getIncomeDate());
        entity.setDescription(income.getDescription());
        return entity;
    }
}