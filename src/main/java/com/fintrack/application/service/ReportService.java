package com.fintrack.application.service;

import com.fintrack.application.dto.response.ReportResponse;
import com.fintrack.domain.repository.CategoryRepository;
import com.fintrack.domain.repository.ExpenseRepository;
import com.fintrack.domain.repository.IncomeRepository;
import com.fintrack.domain.repository.PaymentMethodRepository;
import com.fintrack.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReportService {

    private BigDecimal orZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final CategoryRepository categoryRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;

    public ReportService(ExpenseRepository expenseRepository,
                         IncomeRepository incomeRepository,
                         CategoryRepository categoryRepository,
                         PaymentMethodRepository paymentMethodRepository,
                         UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.categoryRepository = categoryRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.userRepository = userRepository;
    }

    public ReportResponse getMonthlyReport(UUID userId, int month, int year) {
        // Totales del mes actual
        BigDecimal totalIncomes = orZero(incomeRepository
                .sumByUserIdAndMonthAndYear(userId, month, year));
        BigDecimal totalExpenses = orZero(expenseRepository
                .sumByUserIdAndMonthAndYear(userId, month, year));

        // Totales del mes anterior
        int prevMonth = month == 1 ? 12 : month - 1;
        int prevYear = month == 1 ? year - 1 : year;
        BigDecimal previousIncomes = orZero(incomeRepository
                .sumByUserIdAndMonthAndYear(userId, prevMonth, prevYear));
        BigDecimal previousExpenses = orZero(expenseRepository
                .sumByUserIdAndMonthAndYear(userId, prevMonth, prevYear));

        // Gastos por categoría
        List<Object[]> byCategory = expenseRepository
                .sumByCategoryAndMonthAndYear(userId, month, year);
        List<ReportResponse.CategorySummary> categorySummaries = new ArrayList<>();

        for (Object[] row : byCategory) {
            UUID categoryId = (UUID) row[0];
            BigDecimal total = (BigDecimal) row[1];

            ReportResponse.CategorySummary summary = new ReportResponse.CategorySummary();
            summary.setTotal(total);
            summary.setPercentage(totalExpenses.compareTo(BigDecimal.ZERO) > 0
                    ? total.multiply(BigDecimal.valueOf(100))
                            .divide(totalExpenses, 2, RoundingMode.HALF_UP)
                            .doubleValue()
                    : 0);

            categoryRepository.findById(categoryId)
                    .ifPresent(cat -> summary.setCategoryName(cat.getName()));

            categorySummaries.add(summary);
        }

        // Gastos por método de pago
        List<Object[]> byPayment = expenseRepository
                .sumByPaymentMethodAndMonthAndYear(userId, month, year);
        List<ReportResponse.PaymentMethodSummary> paymentSummaries = new ArrayList<>();

        for (Object[] row : byPayment) {
            UUID pmId = (UUID) row[0];
            BigDecimal total = (BigDecimal) row[1];

            ReportResponse.PaymentMethodSummary summary = new ReportResponse.PaymentMethodSummary();
            summary.setTotal(total);
            summary.setPercentage(totalExpenses.compareTo(BigDecimal.ZERO) > 0
                    ? total.multiply(BigDecimal.valueOf(100))
                            .divide(totalExpenses, 2, RoundingMode.HALF_UP)
                            .doubleValue()
                    : 0);

            paymentMethodRepository.findById(pmId)
                    .ifPresent(pm -> summary.setPaymentMethodName(pm.getName()));

            paymentSummaries.add(summary);
        }

        // Moneda del usuario
        String currency = userRepository.findById(userId)
                .map(u -> u.getPreferredCurrency()).orElse("PEN");

        ReportResponse report = new ReportResponse();
        report.setMonth(month);
        report.setYear(year);
        report.setCurrency(currency);
        report.setTotalIncomes(totalIncomes);
        report.setTotalExpenses(totalExpenses);
        report.setBalance(totalIncomes.subtract(totalExpenses));
        report.setPreviousIncomes(previousIncomes);
        report.setPreviousExpenses(previousExpenses);
        report.setIncomeVariation(calculateVariation(previousIncomes, totalIncomes));
        report.setExpenseVariation(calculateVariation(previousExpenses, totalExpenses));
        report.setExpensesByCategory(categorySummaries);
        report.setExpensesByPaymentMethod(paymentSummaries);

        return report;
    }

    private double calculateVariation(BigDecimal previous, BigDecimal current) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) return 0;
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}