package com.expensetracker.service;

import org.springframework.stereotype.Service;

import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.LoanRepository;
import com.expensetracker.repository.EmiPaymentRepository;
import com.expensetracker.entity.Loan;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.expensetracker.entity.EmiPayment;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final ExpenseRepository expenseRepository;
    private final LoanRepository loanRepository;
    private final EmiPaymentRepository emiPaymentRepository;
    private final EmiCalculator emiCalculator;


    public DashboardService(
            ExpenseRepository expenseRepository,
            LoanRepository loanRepository,
            EmiPaymentRepository emiPaymentRepository,
            EmiCalculator emiCalculator) {

        this.expenseRepository = expenseRepository;
        this.loanRepository = loanRepository;
        this.emiPaymentRepository = emiPaymentRepository;
        this.emiCalculator = emiCalculator;
    }
    public BigDecimal getMonthlyExpenses() {

        int year=LocalDate.now().getYear();
        LocalDate  startDate = LocalDate.of(year, 1, 1 );

        LocalDate endDate = LocalDate.of(year + 1, 1, 1);

        BigDecimal total = expenseRepository.getMonthlyTotal(
                startDate,
                endDate
        );

        return total == null ? BigDecimal.ZERO : total;
    }
    public long getTotalLoans() {
    	return loanRepository.count();
    }
    public BigDecimal getTotalLoanPrincipal() {
        return loanRepository.findAll()
                .stream()
                .map(Loan::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public long getTotalPaidEmis() {
        return emiPaymentRepository.countByStatus("PAID");
    }
    public long getTotalPendingEmis() {
    	return emiPaymentRepository.countByStatus("PENDING");    	
    }
    public long getTotalOverdueEmis() {
    	return emiPaymentRepository.findByStatusAndDueDateBefore("PENDING", LocalDate.now()).size();
    }
    public BigDecimal getTotalPaidEmiAmount() {
    	return emiPaymentRepository.findByStatus("PAID").stream().map(EmiPayment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    public BigDecimal getTotalPendingEmiAmount() {
    	return emiPaymentRepository.findByStatus("PENDING").stream().map(EmiPayment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    public BigDecimal getTotalOverdueEmiAmount() {
    	return emiPaymentRepository.findByStatusAndDueDateBefore("PENDING",LocalDate.now()).stream().map(EmiPayment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    public BigDecimal getTotalOutstandingPrincipal() {
        return loanRepository.findAll()
                .stream()
                .map(loan -> {
                	List<EmiPayment> payments =
                            emiPaymentRepository.findByLoanIdAndStatus(
                                    loan.getId(), "PAID");

                    return emiCalculator.calculateOutstandingBalance(
                            loan.getPrincipalAmount(),
                            loan.getAnnualInterestRate(),
                            loan.getStartDate(),
                            payments,
                            LocalDate.now()
                    );
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public List<Map<String, Object>> getMonthlyExpenseTrend() {

        List<Map<String, Object>> result = new ArrayList<>();

        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);

        // Get the latest 12 months
        for (int i = 11; i >= 0; i--) {

            LocalDate startDate = currentMonth.minusMonths(i);
            LocalDate endDate = startDate.plusMonths(1);

            BigDecimal total = expenseRepository.getMonthlyTotal(
                    startDate, endDate);

            if (total == null) {
                total = BigDecimal.ZERO;
            }

            Map<String, Object> monthData = new HashMap<>();

            monthData.put("month", startDate.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy")));
            monthData.put("amount", total);

            result.add(monthData);
        }

        return result;
    }
    }
