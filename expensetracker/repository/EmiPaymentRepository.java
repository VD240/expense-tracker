package com.expensetracker.repository;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import com.expensetracker.entity.EmiPayment;

public interface EmiPaymentRepository
        extends JpaRepository<EmiPayment, Long> {
	
	boolean existsByLoanId(Long loanid);
	long countByLoanIdAndStatus(Long loanId,String status);

	List<EmiPayment>findByLoanId(Long loanId);
	List<EmiPayment>findByLoanIdAndStatus(Long loanId,String status);
	List<EmiPayment>findByStatusAndDueDateBefore(String status,LocalDate date);
	long countByStatus(String status);
	List<EmiPayment>findByStatus(String status);
}
