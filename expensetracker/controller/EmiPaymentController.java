package com.expensetracker.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.expensetracker.service.EmiSummaryService;
import org.springframework.web.bind.annotation.*;
import com.expensetracker.entity.EmiPayment;
import com.expensetracker.repository.EmiPaymentRepository;
import com.expensetracker.service.EmiScheduleService;
import java.time.LocalDate;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/emi-payments")
public class EmiPaymentController {

    private final EmiPaymentRepository emiPaymentRepository;
    private final EmiScheduleService emiScheduleService;
    private final EmiSummaryService emiSummaryService;

    public EmiPaymentController(EmiPaymentRepository emiPaymentRepository,EmiScheduleService emiScheduleService,EmiSummaryService emiSummaryService) {
        this.emiPaymentRepository = emiPaymentRepository;
        this.emiScheduleService =emiScheduleService;
        this.emiSummaryService=emiSummaryService;
    }

    @PostMapping
    public EmiPayment addPayment(@RequestBody EmiPayment payment) {
        return emiPaymentRepository.save(payment);
    }

    @GetMapping
    public List<EmiPayment> getAllPayments() {
        return emiPaymentRepository.findAll();
    }
    @PutMapping("/{id}/pay")
    public EmiPayment markAsPaid(@PathVariable Long id) {

        EmiPayment payment = emiPaymentRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found")
                );
        if ("PAID".equalsIgnoreCase(payment.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This EMI is already paid"
            );
        }

        payment.setStatus("PAID");
        payment.setPaymentDate(LocalDate.now());

        return emiPaymentRepository.save(payment);
    }
    @GetMapping("/loan/{loanId}")
    public List<EmiPayment> getPaymentByLoan(@PathVariable Long loanId){
    	return emiPaymentRepository.findByLoanId(loanId);
    }
@GetMapping("/{id}")
public EmiPayment getPaymentById(@PathVariable Long id) {
	return emiPaymentRepository.findById(id).orElseThrow(() -> 
	new ResponseStatusException(HttpStatus.NOT_FOUND,"EMI payment not found"));
}
@PostMapping("/generate-schedule/{loanId}")
public List<EmiPayment> generateSchedule(
        @PathVariable Long loanId) {

    return emiScheduleService.generateSchedule(loanId);
}
@GetMapping("/loan/{loanId}/summary")
public Map<String, Object> getLoanSummary(@PathVariable Long loanId) {

    return emiSummaryService.getLoanSummary(loanId);
}
@GetMapping("/overdue")
public List<EmiPayment>getOverduePayments(){ 
	return emiSummaryService.getOverduePayments();
}
@GetMapping("/loan/{loanId}/outstanding-principal")
public BigDecimal getOutstandingPrincipal(
        @PathVariable Long loanId) {

    return emiSummaryService.getOutstandingPrincipal(loanId);
}
}

