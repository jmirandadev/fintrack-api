package com.fintrack.domain.repository;

import com.fintrack.domain.model.SavingGoal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavingGoalRepository {
    SavingGoal save(SavingGoal goal);
    Optional<SavingGoal> findByIdAndUserId(UUID id, UUID userId);
    List<SavingGoal> findByUserId(UUID userId);
    void deleteByIdAndUserId(UUID id, UUID userId);
}