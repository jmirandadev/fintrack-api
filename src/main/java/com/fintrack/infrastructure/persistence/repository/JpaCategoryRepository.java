package com.fintrack.infrastructure.persistence.repository;

import com.fintrack.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaCategoryRepository extends JpaRepository<CategoryEntity, UUID> {

    List<CategoryEntity> findByUserId(UUID userId);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);

    // Retorna globales (user_id IS NULL) + las del usuario
    @Query("SELECT c FROM CategoryEntity c WHERE c.isActive = true AND (c.userId IS NULL OR c.userId = :userId)")
    List<CategoryEntity> findAvailableForUser(@Param("userId") UUID userId);
}