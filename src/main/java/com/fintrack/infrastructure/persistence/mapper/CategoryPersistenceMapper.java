package com.fintrack.infrastructure.persistence.mapper;

import com.fintrack.domain.model.Category;
import com.fintrack.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.stereotype.Component;

@Component
public class CategoryPersistenceMapper {

    public Category toDomain(CategoryEntity entity) {
        if (entity == null) return null;
        Category category = new Category();
        category.setId(entity.getId());
        category.setUserId(entity.getUserId());
        category.setName(entity.getName());
        category.setIcon(entity.getIcon());
        category.setColor(entity.getColor());
        category.setActive(entity.isActive());
        category.setCreatedAt(entity.getCreatedAt());
        return category;
    }

    public CategoryEntity toEntity(Category category) {
        if (category == null) return null;
        CategoryEntity entity = new CategoryEntity();
        entity.setId(category.getId());
        entity.setUserId(category.getUserId());
        entity.setName(category.getName());
        entity.setIcon(category.getIcon());
        entity.setColor(category.getColor());
        entity.setActive(category.isActive());
        return entity;
    }
}