package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.Expense;
import com.fintrack.domain.repository.ExpenseRepository;
import com.fintrack.infrastructure.persistence.mapper.ExpensePersistenceMapper;
import com.fintrack.infrastructure.persistence.repository.JpaExpenseRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class ExpenseRepositoryImpl implements ExpenseRepository {

    private final JpaExpenseRepository jpaExpenseRepository;
    private final ExpensePersistenceMapper mapper;

    public ExpenseRepositoryImpl(JpaExpenseRepository jpaExpenseRepository,
            ExpensePersistenceMapper mapper) {
        this.jpaExpenseRepository = jpaExpenseRepository;
        this.mapper = mapper;
    }

    @Override
    public Expense save(Expense expense) {
        return mapper.toDomain(jpaExpenseRepository.save(toEntity(expense)));
    }

    @Override
    public Optional<Expense> findByIdAndUserId(UUID id, UUID userId) {
        return jpaExpenseRepository.findByIdAndUserId(id, userId).map(mapper::toDomain);
    }

    @Override
    public List<Expense> findByUserId(UUID userId) {
        return jpaExpenseRepository.findByUserIdOrderByExpenseDateDesc(userId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Expense> findByUserIdAndDateBetween(UUID userId, LocalDate from, LocalDate to) {
        return jpaExpenseRepository
                .findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(userId, from, to)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Expense> findByUserIdAndCategoryId(UUID userId, UUID categoryId) {
        return jpaExpenseRepository
                .findByUserIdAndCategoryIdOrderByExpenseDateDesc(userId, categoryId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public BigDecimal sumByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId, UUID categoryId, int month, int year) {
        return jpaExpenseRepository
                .sumByUserIdAndCategoryIdAndMonthAndYear(userId, categoryId, month, year);
    }

    @Override
    public BigDecimal sumByUserIdAndMonthAndYear(UUID userId, int month, int year) {
        return jpaExpenseRepository.sumByUserIdAndMonthAndYear(userId, month, year);
    }

    @Override
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpaExpenseRepository.deleteByIdAndUserId(id, userId);
    }

    @Override
    public List<Object[]> sumByCategoryAndMonthAndYear(UUID userId, int month, int year) {
        return jpaExpenseRepository.sumByCategoryAndMonthAndYear(userId, month, year);
    }

    @Override
    public List<Object[]> sumByPaymentMethodAndMonthAndYear(UUID userId, int month, int year) {
        return jpaExpenseRepository.sumByPaymentMethodAndMonthAndYear(userId, month, year);
    }

    private com.fintrack.infrastructure.persistence.entity.ExpenseEntity toEntity(Expense expense) {
        com.fintrack.infrastructure.persistence.entity.ExpenseEntity entity = new com.fintrack.infrastructure.persistence.entity.ExpenseEntity();
        entity.setId(expense.getId());
        entity.setUserId(expense.getUserId());
        entity.setAmount(expense.getAmount());
        entity.setCurrency(expense.getCurrency());
        entity.setExpenseDate(expense.getExpenseDate());
        entity.setDescription(expense.getDescription());
        entity.setNotes(expense.getNotes());
        entity.setReceiptUrl(expense.getReceiptUrl());

        com.fintrack.infrastructure.persistence.entity.CategoryEntity cat = new com.fintrack.infrastructure.persistence.entity.CategoryEntity();
        cat.setId(expense.getCategoryId());
        entity.setCategory(cat);

        com.fintrack.infrastructure.persistence.entity.PaymentMethodEntity pm = new com.fintrack.infrastructure.persistence.entity.PaymentMethodEntity();
        pm.setId(expense.getPaymentMethodId());
        entity.setPaymentMethod(pm);

        return entity;
    }
}