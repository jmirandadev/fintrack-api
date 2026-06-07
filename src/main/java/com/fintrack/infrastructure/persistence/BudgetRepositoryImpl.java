package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.Budget;
import com.fintrack.domain.repository.BudgetRepository;
import com.fintrack.infrastructure.persistence.entity.BudgetEntity;
import com.fintrack.infrastructure.persistence.entity.CategoryEntity;
import com.fintrack.infrastructure.persistence.mapper.BudgetPersistenceMapper;
import com.fintrack.infrastructure.persistence.repository.JpaBudgetRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class BudgetRepositoryImpl implements BudgetRepository {

    private final JpaBudgetRepository jpaBudgetRepository;
    private final BudgetPersistenceMapper mapper;

    public BudgetRepositoryImpl(JpaBudgetRepository jpaBudgetRepository,
                                 BudgetPersistenceMapper mapper) {
        this.jpaBudgetRepository = jpaBudgetRepository;
        this.mapper = mapper;
    }

    @Override
    public Budget save(Budget budget) {
        BudgetEntity entity = mapper.toEntity(budget);
        if (budget.getCategoryId() != null) {
            CategoryEntity cat = new CategoryEntity();
            cat.setId(budget.getCategoryId());
            entity.setCategory(cat);
        }
        return mapper.toDomain(jpaBudgetRepository.save(entity));
    }

    @Override
    public Optional<Budget> findByIdAndUserId(UUID id, UUID userId) {
        return jpaBudgetRepository.findByIdAndUserId(id, userId).map(mapper::toDomain);
    }

    @Override
    public List<Budget> findByUserIdAndMonthAndYear(UUID userId, int month, int year) {
        return jpaBudgetRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId, UUID categoryId, int month, int year) {
        return jpaBudgetRepository
                .findByUserIdAndCategoryIdAndMonthAndYear(userId, categoryId, month, year)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId, UUID categoryId, int month, int year) {
        return jpaBudgetRepository
                .existsByUserIdAndCategoryIdAndMonthAndYear(userId, categoryId, month, year);
    }

    @Override
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpaBudgetRepository.deleteByIdAndUserId(id, userId);
    }
}