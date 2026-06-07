package com.fintrack.application.service;

import com.fintrack.application.dto.request.CategoryRequest;
import com.fintrack.application.dto.response.CategoryResponse;
import com.fintrack.domain.exception.AccessDeniedException;
import com.fintrack.domain.exception.ResourceNotFoundException;
import com.fintrack.domain.model.Category;
import com.fintrack.domain.repository.CategoryRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Retorna globales + personalizadas del usuario
    public List<CategoryResponse> findAllForUser(UUID userId) {
        return categoryRepository.findAvailableForUser(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public CategoryResponse create(UUID userId, CategoryRequest request) {
        Category category = new Category();
        category.setUserId(userId);
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setColor(request.getColor());
        category.setActive(true);
        category.setCreatedAt(LocalDateTime.now());

        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse update(UUID userId, UUID categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", categoryId));

        // Solo puede editar sus propias categorías
        if (category.isGlobal()) {
            throw new AccessDeniedException("No puedes editar una categoría global");
        }
        if (!category.getUserId().equals(userId)) {
            throw new AccessDeniedException();
        }

        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setColor(request.getColor());

        return toResponse(categoryRepository.save(category));
    }

    public void delete(UUID userId, UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", categoryId));

        if (category.isGlobal()) {
            throw new AccessDeniedException("No puedes eliminar una categoría global");
        }
        if (!category.getUserId().equals(userId)) {
            throw new AccessDeniedException();
        }

        categoryRepository.deleteByIdAndUserId(categoryId, userId);
    }

    private CategoryResponse toResponse(Category category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setIcon(category.getIcon());
        response.setColor(category.getColor());
        response.setGlobal(category.isGlobal());
        return response;
    }
}