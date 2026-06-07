package com.fintrack.application.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ReportResponse {

    private int month;
    private int year;
    private String currency;

    // Totales del período
    private BigDecimal totalIncomes;
    private BigDecimal totalExpenses;
    private BigDecimal balance;

    // Comparación vs período anterior
    private BigDecimal previousIncomes;
    private BigDecimal previousExpenses;
    private double incomeVariation;    // porcentaje de cambio
    private double expenseVariation;   // porcentaje de cambio

    // Gastos agrupados por categoría
    private List<CategorySummary> expensesByCategory;

    // Gastos agrupados por método de pago
    private List<PaymentMethodSummary> expensesByPaymentMethod;

    public static class CategorySummary {
        private String categoryName;
        private BigDecimal total;
        private double percentage;

        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }

        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }

    public static class PaymentMethodSummary {
        private String paymentMethodName;
        private BigDecimal total;
        private double percentage;

        public String getPaymentMethodName() { return paymentMethodName; }
        public void setPaymentMethodName(String name) { this.paymentMethodName = name; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }

        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getTotalIncomes() { return totalIncomes; }
    public void setTotalIncomes(BigDecimal totalIncomes) { this.totalIncomes = totalIncomes; }

    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public BigDecimal getPreviousIncomes() { return previousIncomes; }
    public void setPreviousIncomes(BigDecimal previousIncomes) { this.previousIncomes = previousIncomes; }

    public BigDecimal getPreviousExpenses() { return previousExpenses; }
    public void setPreviousExpenses(BigDecimal previousExpenses) { this.previousExpenses = previousExpenses; }

    public double getIncomeVariation() { return incomeVariation; }
    public void setIncomeVariation(double incomeVariation) { this.incomeVariation = incomeVariation; }

    public double getExpenseVariation() { return expenseVariation; }
    public void setExpenseVariation(double expenseVariation) { this.expenseVariation = expenseVariation; }

    public List<CategorySummary> getExpensesByCategory() { return expensesByCategory; }
    public void setExpensesByCategory(List<CategorySummary> expensesByCategory) {
        this.expensesByCategory = expensesByCategory;
    }

    public List<PaymentMethodSummary> getExpensesByPaymentMethod() { return expensesByPaymentMethod; }
    public void setExpensesByPaymentMethod(List<PaymentMethodSummary> list) {
        this.expensesByPaymentMethod = list;
    }
}