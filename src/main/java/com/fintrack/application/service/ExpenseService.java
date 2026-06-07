package com.fintrack.application.service;

import com.fintrack.application.dto.request.ExpenseRequest;
import com.fintrack.application.dto.response.ExpenseResponse;
import com.fintrack.domain.exception.AccessDeniedException;
import com.fintrack.domain.exception.ResourceNotFoundException;
import com.fintrack.domain.model.Category;
import com.fintrack.domain.model.Expense;
import com.fintrack.domain.model.PaymentMethod;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.domain.repository.ExpenseRepository;
import com.fintrack.domain.repository.PaymentMethodRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                          CategoryRepository categoryRepository,
                          PaymentMethodRepository paymentMethodRepository) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    public ExpenseResponse create(UUID userId, ExpenseRequest request) {
        // Valida que la categoría exista y esté disponible para el usuario
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", request.getCategoryId()));

        // Valida que el método de pago exista
        PaymentMethod paymentMethod = paymentMethodRepository
                .findById(request.getPaymentMethodId())
                .orElseThrow(() -> new ResourceNotFoundException("Método de pago", request.getPaymentMethodId()));

        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setCategoryId(category.getId());
        expense.setPaymentMethodId(paymentMethod.getId());
        expense.setAmount(request.getAmount());
        expense.setCurrency(request.getCurrency());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setNotes(request.getNotes());
        expense.setCreatedAt(LocalDateTime.now());
        expense.setUpdatedAt(LocalDateTime.now());

        Expense saved = expenseRepository.save(expense);
        return toResponse(saved, category, paymentMethod);
    }

    public List<ExpenseResponse> findAll(UUID userId, LocalDate from, LocalDate to) {
        List<Expense> expenses;

        if (from != null && to != null) {
            expenses = expenseRepository.findByUserIdAndDateBetween(userId, from, to);
        } else {
            expenses = expenseRepository.findByUserId(userId);
        }

        return expenses.stream().map(e -> {
            Category cat = categoryRepository.findById(e.getCategoryId())
                    .orElse(null);
            PaymentMethod pm = paymentMethodRepository.findById(e.getPaymentMethodId())
                    .orElse(null);
            return toResponse(e, cat, pm);
        }).collect(Collectors.toList());
    }

    public ExpenseResponse findById(UUID userId, UUID expenseId) {
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto", expenseId));

        Category category = categoryRepository.findById(expense.getCategoryId()).orElse(null);
        PaymentMethod pm = paymentMethodRepository.findById(expense.getPaymentMethodId()).orElse(null);

        return toResponse(expense, category, pm);
    }

    public ExpenseResponse update(UUID userId, UUID expenseId, ExpenseRequest request) {
        Expense expense = expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto", expenseId));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", request.getCategoryId()));

        PaymentMethod paymentMethod = paymentMethodRepository
                .findById(request.getPaymentMethodId())
                .orElseThrow(() -> new ResourceNotFoundException("Método de pago", request.getPaymentMethodId()));

        expense.setCategoryId(category.getId());
        expense.setPaymentMethodId(paymentMethod.getId());
        expense.setAmount(request.getAmount());
        expense.setCurrency(request.getCurrency());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setNotes(request.getNotes());
        expense.setUpdatedAt(LocalDateTime.now());

        Expense updated = expenseRepository.save(expense);
        return toResponse(updated, category, paymentMethod);
    }

    public void delete(UUID userId, UUID expenseId) {
        expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Gasto", expenseId));
        expenseRepository.deleteByIdAndUserId(expenseId, userId);
    }

    private ExpenseResponse toResponse(Expense expense, Category category,
                                        PaymentMethod paymentMethod) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setAmount(expense.getAmount());
        response.setCurrency(expense.getCurrency());
        response.setExpenseDate(expense.getExpenseDate());
        response.setDescription(expense.getDescription());
        response.setNotes(expense.getNotes());
        response.setCreatedAt(expense.getCreatedAt());
        response.setUpdatedAt(expense.getUpdatedAt());

        if (category != null) {
            response.setCategoryId(category.getId());
            response.setCategoryName(category.getName());
        }
        if (paymentMethod != null) {
            response.setPaymentMethodId(paymentMethod.getId());
            response.setPaymentMethodName(paymentMethod.getName());
        }
        return response;
    }
}