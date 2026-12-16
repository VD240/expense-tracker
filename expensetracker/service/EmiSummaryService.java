package com.expensetracker.service;

import java.math.BigDecimal;
import com.expensetracker.entity.Loan;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import java.util.List;
import com.expensetracker.entity.EmiPayment;
import org.springframework.stereotype.Service;
import com.expensetracker.repository.EmiPaymentRepository;
import com.expensetracker.repository.LoanRepository;
import com.expensetracker.service.EmiCalculator;

@Service
public class EmiSummaryService {

    private final EmiPaymentRepository emiPaymentRepository;
    private final LoanRepository loanRepository;
    private final EmiCalculator emiCalculator;

    public EmiSummaryService(EmiPaymentRepository emiPaymentRepository,LoanRepository loanRepository,EmiCalculator emiCalculator) {
        this.emiPaymentRepository = emiPaymentRepository;
        this.loanRepository=loanRepository;
        this.emiCalculator=emiCalculator;
    }

    public Map<String, Object> getLoanSummary(Long loanId) {

        long paidCount =
                emiPaymentRepository.countByLoanIdAndStatus(loanId, "PAID");

        long pendingCount =
                emiPaymentRepository.countByLoanIdAndStatus(loanId, "PENDING");

        BigDecimal paidAmount =
                emiPaymentRepository.findByLoanIdAndStatus(loanId, "PAID")
                .stream()
                .map(payment -> payment.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingAmount =
                emiPaymentRepository.findByLoanIdAndStatus(loanId, "PENDING")
                .stream()
                .map(payment -> payment.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> summary = new HashMap<>();

        summary.put("paidEmis", paidCount);
        summary.put("pendingEmis", pendingCount);
        summary.put("totalEmis", paidCount + pendingCount);
        summary.put("paidAmount", paidAmount);
        summary.put("remainingScheduledAmount", pendingAmount);

        return summary;
    }
public List<EmiPayment>getOverduePayments(){
	return emiPaymentRepository.findByStatusAndDueDateBefore("PENDING",LocalDate.now());
}

public BigDecimal getOutstandingPrincipal(Long loanId) {
	

	    Loan loan = loanRepository.findById(loanId)
	            .orElseThrow(() -> new ResponseStatusException(
	                    HttpStatus.NOT_FOUND, "Loan not found"));

	    List<EmiPayment> payments =
	            emiPaymentRepository.findByLoanIdAndStatus(loanId, "PAID");

	    return emiCalculator.calculateOutstandingBalance(
	            loan.getPrincipalAmount(),
	            loan.getAnnualInterestRate(),
	            loan.getStartDate(),
	            payments,
	            LocalDate.now()
	    );
	}
}

