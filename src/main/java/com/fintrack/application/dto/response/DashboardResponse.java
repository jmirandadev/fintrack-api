package com.fintrack.application.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class DashboardResponse {

    private BigDecimal totalIncomes;
    private BigDecimal totalExpenses;
    private BigDecimal balance;
    private String currency;
    private int month;
    private int year;
    private List<ExpenseResponse> recentExpenses;
    private List<BudgetResponse> budgets;

    public DashboardResponse() {}

    public BigDecimal getTotalIncomes() { return totalIncomes; }
    public void setTotalIncomes(BigDecimal totalIncomes) { this.totalIncomes = totalIncomes; }

    public BigDecimal getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(BigDecimal totalExpenses) { this.totalExpenses = totalExpenses; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public List<ExpenseResponse> getRecentExpenses() { return recentExpenses; }
    public void setRecentExpenses(List<ExpenseResponse> recentExpenses) {
        this.recentExpenses = recentExpenses;
    }

    public List<BudgetResponse> getBudgets() { return budgets; }
    public void setBudgets(List<BudgetResponse> budgets) { this.budgets = budgets; }
}