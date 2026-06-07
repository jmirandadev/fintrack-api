package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.SavingGoal;
import com.fintrack.domain.repository.SavingGoalRepository;
import com.fintrack.infrastructure.persistence.entity.SavingGoalEntity;
import com.fintrack.infrastructure.persistence.repository.JpaSavingGoalRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class SavingGoalRepositoryImpl implements SavingGoalRepository {

    private final JpaSavingGoalRepository jpaRepository;

    public SavingGoalRepositoryImpl(JpaSavingGoalRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SavingGoal save(SavingGoal goal) {
        return toDomain(jpaRepository.save(toEntity(goal)));
    }

    @Override
    public Optional<SavingGoal> findByIdAndUserId(UUID id, UUID userId) {
        return jpaRepository.findByIdAndUserId(id, userId).map(this::toDomain);
    }

    @Override
    public List<SavingGoal> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId)
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpaRepository.deleteByIdAndUserId(id, userId);
    }

    private SavingGoal toDomain(SavingGoalEntity entity) {
        SavingGoal goal = new SavingGoal();
        goal.setId(entity.getId());
        goal.setUserId(entity.getUserId());
        goal.setName(entity.getName());
        goal.setTargetAmount(entity.getTargetAmount());
        goal.setCurrentAmount(entity.getCurrentAmount());
        goal.setCurrency(entity.getCurrency());
        goal.setTargetDate(entity.getTargetDate());
        goal.setStatus(SavingGoal.GoalStatus.valueOf(entity.getStatus().name()));
        goal.setCreatedAt(entity.getCreatedAt());
        goal.setUpdatedAt(entity.getUpdatedAt());
        return goal;
    }

    private SavingGoalEntity toEntity(SavingGoal goal) {
        SavingGoalEntity entity = new SavingGoalEntity();
        entity.setId(goal.getId());
        entity.setUserId(goal.getUserId());
        entity.setName(goal.getName());
        entity.setTargetAmount(goal.getTargetAmount());
        entity.setCurrentAmount(goal.getCurrentAmount());
        entity.setCurrency(goal.getCurrency());
        entity.setTargetDate(goal.getTargetDate());
        entity.setStatus(SavingGoalEntity.Status.valueOf(goal.getStatus().name()));
        return entity;
    }
}