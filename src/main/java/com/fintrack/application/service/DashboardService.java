package com.fintrack.application.service;

import com.fintrack.application.dto.response.DashboardResponse;
import com.fintrack.application.dto.response.ExpenseResponse;
import com.fintrack.domain.model.Category;
import com.fintrack.domain.model.Expense;
import com.fintrack.domain.model.PaymentMethod;
import com.fintrack.domain.repository.BudgetRepository;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.domain.repository.ExpenseRepository;
import com.fintrack.domain.repository.IncomeRepository;
import com.fintrack.domain.repository.PaymentMethodRepository;
import com.fintrack.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;
    private final BudgetService budgetService;

    public DashboardService(ExpenseRepository expenseRepository,
                             IncomeRepository incomeRepository,
                             BudgetRepository budgetRepository,
                             CategoryRepository categoryRepository,
                             PaymentMethodRepository paymentMethodRepository,
                             UserRepository userRepository,
                             BudgetService budgetService) {
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.userRepository = userRepository;
        this.budgetService = budgetService;
    }

    public DashboardResponse getDashboard(UUID userId) {
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        // Totales del mes
        BigDecimal totalIncomes = incomeRepository
                .sumByUserIdAndMonthAndYear(userId, month, year);
        BigDecimal totalExpenses = expenseRepository
                .sumByUserIdAndMonthAndYear(userId, month, year);
        BigDecimal balance = totalIncomes.subtract(totalExpenses);

        // Últimos 10 gastos
        List<Expense> recentExpenses = expenseRepository.findByUserId(userId)
                .stream().limit(10).collect(Collectors.toList());

        List<ExpenseResponse> recentExpenseResponses = recentExpenses.stream().map(e -> {
            ExpenseResponse response = new ExpenseResponse();
            response.setId(e.getId());
            response.setAmount(e.getAmount());
            response.setCurrency(e.getCurrency());
            response.setExpenseDate(e.getExpenseDate());
            response.setDescription(e.getDescription());
            response.setCreatedAt(e.getCreatedAt());

            categoryRepository.findById(e.getCategoryId()).ifPresent(cat -> {
                response.setCategoryId(cat.getId());
                response.setCategoryName(cat.getName());
            });
            paymentMethodRepository.findById(e.getPaymentMethodId()).ifPresent(pm -> {
                response.setPaymentMethodId(pm.getId());
                response.setPaymentMethodName(pm.getName());
            });
            return response;
        }).collect(Collectors.toList());

        // Presupuestos del mes con consumo
        var budgets = budgetService.findByMonthAndYear(userId, month, year);

        // Moneda preferida del usuario
        String currency = userRepository.findById(userId)
                .map(u -> u.getPreferredCurrency())
                .orElse("PEN");

        DashboardResponse dashboard = new DashboardResponse();
        dashboard.setTotalIncomes(totalIncomes);
        dashboard.setTotalExpenses(totalExpenses);
        dashboard.setBalance(balance);
        dashboard.setCurrency(currency);
        dashboard.setMonth(month);
        dashboard.setYear(year);
        dashboard.setRecentExpenses(recentExpenseResponses);
        dashboard.setBudgets(budgets);

        return dashboard;
    }
}