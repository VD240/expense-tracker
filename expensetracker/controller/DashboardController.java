package com.expensetracker.controller;

import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;

import com.expensetracker.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }
    @GetMapping("/monthly-expenses")
    public BigDecimal getMonthlyExpenses() {
        return dashboardService.getMonthlyExpenses();
    }
    @GetMapping("/total-loans")
    public long getTotalLoans() {
        return dashboardService.getTotalLoans();
    }
    @GetMapping("/total-loan-principal")
    public BigDecimal getTotalLoanPrincipal() {
        return dashboardService.getTotalLoanPrincipal();
    }
    @GetMapping("/outstanding-principal")
    public BigDecimal getTotalOutstandingPrincipal() {
        return dashboardService.getTotalOutstandingPrincipal();
    }
    @GetMapping("/total-paid-emis")
    public long getTotalPaidEmis() {
        return dashboardService.getTotalPaidEmis();
    }
    @GetMapping("/total-pending-emis")
    public long getTotalPendingEmis() {
        return dashboardService.getTotalPendingEmis();
    }
    @GetMapping("/total-overdue-emis")
    public long getTotalOverdueEmis() {
        return dashboardService.getTotalOverdueEmis();
    }
    @GetMapping("/total-paid-emi-amount")
    public BigDecimal getTotalPaidEmiAmount() {
        return dashboardService.getTotalPaidEmiAmount();
    }
 // Total pending EMI amount
    @GetMapping("/total-pending-emi-amount")
    public BigDecimal getTotalPendingEmiAmount() {
        return dashboardService.getTotalPendingEmiAmount();
    }

    // Total overdue EMI amount
    @GetMapping("/total-overdue-emi-amount")
    public BigDecimal getTotalOverdueEmiAmount() {
        return dashboardService.getTotalOverdueEmiAmount();
    }
    @GetMapping("/monthly-expense-trend")
    public List<Map<String, Object>> getMonthlyExpenseTrend() {
        return dashboardService.getMonthlyExpenseTrend();
    }
}
