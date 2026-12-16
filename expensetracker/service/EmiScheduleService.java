package com.expensetracker.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.expensetracker.entity.EmiPayment;
import com.expensetracker.entity.Loan;
import com.expensetracker.repository.EmiPaymentRepository;
import com.expensetracker.repository.LoanRepository;

@Service
public class EmiScheduleService {

    private final LoanRepository loanRepository;
    private final EmiPaymentRepository emiPaymentRepository;
    private final EmiCalculator emiCalculator;

    public EmiScheduleService(
            LoanRepository loanRepository,
            EmiPaymentRepository emiPaymentRepository,
            EmiCalculator emiCalculator) {

        this.loanRepository = loanRepository;
        this.emiPaymentRepository = emiPaymentRepository;
        this.emiCalculator = emiCalculator;
    }

    public List<EmiPayment> generateSchedule(Long loanId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Loan not found"
                    ));

        if (emiPaymentRepository.existsByLoanId(loanId)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "EMI schedule already exists for this loan"
            );
        }

        var emiAmount = emiCalculator.calculateEmi(
                loan.getPrincipalAmount(),
                loan.getAnnualInterestRate(),
                loan.getTenureMonths()
        );

        List<EmiPayment> payments = new ArrayList<>();

        for (int i = 1; i <= loan.getTenureMonths(); i++) {

            EmiPayment payment = new EmiPayment();

            payment.setLoan(loan);
            payment.setAmount(emiAmount);
            payment.setDueDate(loan.getStartDate().plusMonths(i));
            payment.setPaymentDate(null);
            payment.setStatus("PENDING");

            payments.add(payment);
        }

        return emiPaymentRepository.saveAll(payments);
    }
}
