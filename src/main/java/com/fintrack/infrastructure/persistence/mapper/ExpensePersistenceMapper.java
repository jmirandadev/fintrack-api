package com.fintrack.infrastructure.persistence.mapper;

import com.fintrack.domain.model.Expense;
import com.fintrack.infrastructure.persistence.entity.ExpenseEntity;
import org.springframework.stereotype.Component;

@Component
public class ExpensePersistenceMapper {

    public Expense toDomain(ExpenseEntity entity) {
        if (entity == null) return null;
        Expense expense = new Expense();
        expense.setId(entity.getId());
        expense.setUserId(entity.getUserId());
        expense.setCategoryId(entity.getCategory().getId());
        expense.setPaymentMethodId(entity.getPaymentMethod().getId());
        expense.setAmount(entity.getAmount());
        expense.setCurrency(entity.getCurrency());
        expense.setExpenseDate(entity.getExpenseDate());
        expense.setDescription(entity.getDescription());
        expense.setNotes(entity.getNotes());
        expense.setReceiptUrl(entity.getReceiptUrl());
        expense.setCreatedAt(entity.getCreatedAt());
        expense.setUpdatedAt(entity.getUpdatedAt());
        return expense;
    }
}