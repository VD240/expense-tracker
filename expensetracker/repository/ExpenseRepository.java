package com.expensetracker.repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import com.expensetracker.entity.Expense;
import java.util.List;
public interface ExpenseRepository extends JpaRepository<Expense,Long>{
	@Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e " +
		       "WHERE e.expenseDate BETWEEN :startDate AND :endDate")
		BigDecimal getMonthlyTotal(
		        @Param("startDate") LocalDate startDate,
		        @Param("endDate") LocalDate endDate
		);
	@Query("SELECT e.category, SUM(e.amount) " +
		       "FROM Expense e GROUP BY e.category")
		List<Object[]> getCategoryWiseTotal();
}
