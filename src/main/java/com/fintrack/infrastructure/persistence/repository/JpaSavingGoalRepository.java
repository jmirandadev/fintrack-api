package com.fintrack.infrastructure.persistence.repository;

import com.fintrack.infrastructure.persistence.entity.SavingGoalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaSavingGoalRepository extends JpaRepository<SavingGoalEntity, UUID> {
    Optional<SavingGoalEntity> findByIdAndUserId(UUID id, UUID userId);
    List<SavingGoalEntity> findByUserId(UUID userId);
    void deleteByIdAndUserId(UUID id, UUID userId);
}