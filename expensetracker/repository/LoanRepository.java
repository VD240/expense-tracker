package com.expensetracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.expensetracker.entity.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {

}
