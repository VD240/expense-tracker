package com.expensetracker.controller;

import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.expensetracker.dto.EmiRequest;
import com.expensetracker.dto.EmiResponse;
import com.expensetracker.service.EmiCalculator;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.expensetracker.entity.Expense;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.web.bind.annotation.*;
import com.expensetracker.entity.Loan;
import com.expensetracker.repository.LoanRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.transaction.annotation.Transactional;
import com.expensetracker.repository.EmiPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseRepository expenseRepository;
  

    public ExpenseController(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @PostMapping
    public Expense addExpense(@Valid @RequestBody Expense expense) {
        return expenseRepository.save(expense);
    }
    @GetMapping 
    public List<Expense>getAllExpenses(){
    	return expenseRepository.findAll();
    }
    @GetMapping("/{id}")
    public Expense getExpenseById(@PathVariable Long id) {

        return expenseRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found with ID: " + id)
                );
    }
    @PutMapping("/{id}")
    public Expense updateExpense(
            @PathVariable Long id,
            @RequestBody Expense updatedExpense) {

        Expense existingExpense = expenseRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found with ID: " + id
                    )
                );

        existingExpense.setTitle(updatedExpense.getTitle());
        existingExpense.setAmount(updatedExpense.getAmount());
        existingExpense.setCategory(updatedExpense.getCategory());
        existingExpense.setExpenseDate(updatedExpense.getExpenseDate());

        return expenseRepository.save(existingExpense);
    }
    @DeleteMapping("/{id}")
    public String deleteExpense(@PathVariable Long id) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found with ID: " + id
                    )
                );

        expenseRepository.delete(expense);

        return "Expense deleted successfully";
    }
    @GetMapping("/summary/monthly")
    public BigDecimal getMonthlySummary(
            @RequestParam int year,
            @RequestParam int month) {

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(
                startDate.lengthOfMonth()
        );

        return expenseRepository.getMonthlyTotal(startDate, endDate);
    }
    @GetMapping("/summary/category")
    public List<Object[]> getCategorySummary() {
        return expenseRepository.getCategoryWiseTotal();
    }
    @RestController
    @RequestMapping("/api/loans")
    public class LoanController {
    	private final LoanRepository loanRepository;
    	private final EmiCalculator emiCalculator;
    	public LoanController(
    	        LoanRepository loanRepository,
    	        EmiCalculator emiCalculator) {

    	    this.loanRepository = loanRepository;
    	    this.emiCalculator = emiCalculator;
    	}
    	
    	@PostMapping("/calculate-emi")
    	public EmiResponse calculateEmi(@Valid @RequestBody EmiRequest request) {

    	    BigDecimal emi = emiCalculator.calculateEmi(
    	            request.getPrincipal(),
    	            request.getAnnualInterestRate(),
    	            request.getTenureMonths()
    	    );

    	    return new EmiResponse(emi);
    	}
    	
    @PostMapping
    public Loan addLoan(@RequestBody Loan loan) {
    	return loanRepository.save(loan);
    }
    @GetMapping
    public List<Loan> getAllLoans(){
    	return loanRepository.findAll();
    	}
    @GetMapping("/{id}")
    public Loan getLoanById(@PathVariable Long id) {

        return loanRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Loan not found with ID: " + id)
                );
    }
    @PutMapping("/{id}")
    public Loan updateLoan(
            @PathVariable Long id,
            @RequestBody Loan updatedLoan) {

        Loan existingLoan = loanRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Loan not found with ID: " + id)
                );

        existingLoan.setLenderName(updatedLoan.getLenderName());
        existingLoan.setLoanType(updatedLoan.getLoanType());
        existingLoan.setPrincipalAmount(updatedLoan.getPrincipalAmount());
        existingLoan.setAnnualInterestRate(updatedLoan.getAnnualInterestRate());
        existingLoan.setTenureMonths(updatedLoan.getTenureMonths());
        existingLoan.setStartDate(updatedLoan.getStartDate());

        return loanRepository.save(existingLoan);
    }
    
    @Autowired
    private EmiPaymentRepository emiPaymentRepository;
    @DeleteMapping("/{id}")
    @Transactional
    public String deleteLoan(@PathVariable Long id) {

        Loan loan = loanRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Loan not found with ID: " + id)
                );

        // Delete associated EMI payment records first
        emiPaymentRepository.deleteAll(
            emiPaymentRepository.findByLoanId(id)
        );

        // Delete the loan
        loanRepository.delete(loan);

        return "Loan and associated EMI records deleted successfully";
    }
    }
}
    	
    

