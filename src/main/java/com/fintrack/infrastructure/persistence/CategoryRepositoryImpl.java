package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.Category;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.fintrack.infrastructure.persistence.repository.JpaCategoryRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class CategoryRepositoryImpl implements CategoryRepository {

    private final JpaCategoryRepository jpaCategoryRepository;
    private final CategoryPersistenceMapper mapper;

    public CategoryRepositoryImpl(JpaCategoryRepository jpaCategoryRepository,
                                   CategoryPersistenceMapper mapper) {
        this.jpaCategoryRepository = jpaCategoryRepository;
        this.mapper = mapper;
    }

    @Override
    public Category save(Category category) {
        return mapper.toDomain(jpaCategoryRepository.save(mapper.toEntity(category)));
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return jpaCategoryRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Category> findAvailableForUser(UUID userId) {
        return jpaCategoryRepository.findAvailableForUser(userId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Category> findByUserId(UUID userId) {
        return jpaCategoryRepository.findByUserId(userId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public boolean existsByIdAndUserId(UUID id, UUID userId) {
        return jpaCategoryRepository.existsByIdAndUserId(id, userId);
    }

    @Override
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpaCategoryRepository.deleteByIdAndUserId(id, userId);
    }
}