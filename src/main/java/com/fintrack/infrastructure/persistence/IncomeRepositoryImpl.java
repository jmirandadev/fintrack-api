package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.Income;
import com.fintrack.domain.repository.IncomeRepository;
import com.fintrack.infrastructure.persistence.mapper.IncomePersistenceMapper;
import com.fintrack.infrastructure.persistence.repository.JpaIncomeRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class IncomeRepositoryImpl implements IncomeRepository {

    private final JpaIncomeRepository jpaIncomeRepository;
    private final IncomePersistenceMapper mapper;

    public IncomeRepositoryImpl(JpaIncomeRepository jpaIncomeRepository,
                                 IncomePersistenceMapper mapper) {
        this.jpaIncomeRepository = jpaIncomeRepository;
        this.mapper = mapper;
    }

    @Override
    public Income save(Income income) {
        return mapper.toDomain(jpaIncomeRepository.save(mapper.toEntity(income)));
    }

    @Override
    public Optional<Income> findByIdAndUserId(UUID id, UUID userId) {
        return jpaIncomeRepository.findByIdAndUserId(id, userId).map(mapper::toDomain);
    }

    @Override
    public List<Income> findByUserId(UUID userId) {
        return jpaIncomeRepository.findByUserIdOrderByIncomeDateDesc(userId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Income> findByUserIdAndDateBetween(UUID userId, LocalDate from, LocalDate to) {
        return jpaIncomeRepository
                .findByUserIdAndIncomeDateBetweenOrderByIncomeDateDesc(userId, from, to)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public BigDecimal sumByUserIdAndMonthAndYear(UUID userId, int month, int year) {
        return jpaIncomeRepository.sumByUserIdAndMonthAndYear(userId, month, year);
    }

    @Override
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpaIncomeRepository.deleteByIdAndUserId(id, userId);
    }
}