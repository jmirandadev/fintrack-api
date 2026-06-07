package com.fintrack.application.service;

import com.fintrack.application.dto.request.BudgetRequest;
import com.fintrack.application.dto.response.BudgetResponse;
import com.fintrack.domain.exception.DuplicateResourceException;
import com.fintrack.domain.exception.ResourceNotFoundException;
import com.fintrack.domain.model.Budget;
import com.fintrack.domain.model.User;
import com.fintrack.domain.repository.BudgetRepository;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.domain.repository.ExpenseRepository;
import com.fintrack.domain.repository.UserRepository;
import com.fintrack.infrastructure.email.EmailService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public BudgetService(BudgetRepository budgetRepository,
                         CategoryRepository categoryRepository,
                         ExpenseRepository expenseRepository,
                         UserRepository userRepository,
                         EmailService emailService) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public BudgetResponse create(UUID userId, BudgetRequest request) {
        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                userId, request.getCategoryId(), request.getMonth(), request.getYear())) {
            throw new DuplicateResourceException("Presupuesto", "categoría/mes/año",
                    request.getCategoryId() + "/" + request.getMonth() + "/" + request.getYear());
        }

        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setCategoryId(request.getCategoryId());
        budget.setLimitAmount(request.getLimitAmount());
        budget.setCurrency(request.getCurrency());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());
        budget.setAlertSent(false);
        budget.setCreatedAt(LocalDateTime.now());
        budget.setUpdatedAt(LocalDateTime.now());

        Budget saved = budgetRepository.save(budget);
        return toResponse(saved, userId);
    }

    public List<BudgetResponse> findByMonthAndYear(UUID userId, int month, int year) {
        return budgetRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .stream()
                .map(b -> toResponse(b, userId))
                .collect(Collectors.toList());
    }

    public BudgetResponse update(UUID userId, UUID budgetId, BudgetRequest request) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Presupuesto", budgetId));

        budget.setLimitAmount(request.getLimitAmount());
        budget.setCurrency(request.getCurrency());
        budget.setAlertSent(false); // resetea alerta al cambiar el límite
        budget.setUpdatedAt(LocalDateTime.now());

        return toResponse(budgetRepository.save(budget), userId);
    }

    public void delete(UUID userId, UUID budgetId) {
        budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Presupuesto", budgetId));
        budgetRepository.deleteByIdAndUserId(budgetId, userId);
    }

    // Verifica todos los presupuestos del mes actual y envía alertas si se superaron
    public void checkAndSendAlerts(UUID userId) {
        java.time.LocalDate now = java.time.LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        List<Budget> budgets = budgetRepository.findByUserIdAndMonthAndYear(userId, month, year);

        for (Budget budget : budgets) {
            if (budget.isAlertSent() || budget.getCategoryId() == null) continue;

            BigDecimal consumed = expenseRepository.sumByUserIdAndCategoryIdAndMonthAndYear(
                    userId, budget.getCategoryId(), month, year);

            if (budget.isExceeded(consumed)) {
                // Envía el email
                categoryRepository.findById(budget.getCategoryId()).ifPresent(cat -> {
                    emailService.sendBudgetAlert(
                            user.getEmail(),
                            user.getFullName(),
                            cat.getName(),
                            budget.getCurrency(),
                            budget.getLimitAmount(),
                            consumed
                    );
                });

                // Marca la alerta como enviada para no enviarla de nuevo
                budget.setAlertSent(true);
                budgetRepository.save(budget);
            }
        }
    }

    private BudgetResponse toResponse(Budget budget, UUID userId) {
        BudgetResponse response = new BudgetResponse();
        response.setId(budget.getId());
        response.setLimitAmount(budget.getLimitAmount());
        response.setCurrency(budget.getCurrency());
        response.setMonth(budget.getMonth());
        response.setYear(budget.getYear());
        response.setCategoryId(budget.getCategoryId());

        BigDecimal consumed = BigDecimal.ZERO;
        if (budget.getCategoryId() != null) {
            consumed = expenseRepository.sumByUserIdAndCategoryIdAndMonthAndYear(
                    userId, budget.getCategoryId(), budget.getMonth(), budget.getYear());

            categoryRepository.findById(budget.getCategoryId()).ifPresent(cat ->
                    response.setCategoryName(cat.getName()));
        }

        response.setConsumed(consumed);
        response.setRemaining(budget.getRemaining(consumed));
        response.setPercentageUsed(budget.getPercentageUsed(consumed));
        response.setExceeded(budget.isExceeded(consumed));

        return response;
    }
}