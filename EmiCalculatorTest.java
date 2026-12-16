package com.expensetracker.service;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;
import com.expensetracker.entity.EmiPayment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import com.expensetracker.service.EmiCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmiCalculatorTest {

    @Test
    void shouldCalculateEmi() {

        EmiCalculator calculator = new EmiCalculator();

        BigDecimal emi = calculator.calculateEmi(
                new BigDecimal("500000"),
                new BigDecimal("10"),
                60
        );

        System.out.println("Monthly EMI: " + emi);

        assertEquals(
                new BigDecimal("10623.52"),
                emi
        );
    }
    @Test
    void shouldCalculateEmiWithZeroInterest() {

        EmiCalculator calculator = new EmiCalculator();

        BigDecimal emi = calculator.calculateEmi(
                new BigDecimal("120000"),
                new BigDecimal("0"),
                12
        );
        
        System.out.println("Zero Interest EMI: " + emi);
        
        assertEquals(new BigDecimal("10000.00"), emi);
    }
    @Test
    void shouldRejectNegativePrincipal() {

        EmiCalculator calculator = new EmiCalculator();

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateEmi(
                        new BigDecimal("-500000"),
                        new BigDecimal("10"),
                        60
                )
        );
        System.out.println("Negative principal rejected successfully");
        }
    @Test
    void shouldRejectZeroTenure() {

        EmiCalculator calculator = new EmiCalculator();

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateEmi(
                        new BigDecimal("120000"),
                        new BigDecimal("10"),
                        0
                )
        );
    }
    @Test
    void testOutstandingPrincipalAfterOnePayment() {

        EmiCalculator calculator = new EmiCalculator();

        BigDecimal result = calculator.calculateOutstandingPrincipal(
                new BigDecimal("200000"),
                new BigDecimal("8"),
                new BigDecimal("17397.69"),
                1
        );

        assertEquals(
                new BigDecimal("183935.64"),
                result
        );
    }
        @Test
        void testOutstandingBalanceUsingActualPaymentDate() {

            EmiCalculator calculator = new EmiCalculator();

            EmiPayment payment = new EmiPayment();
            payment.setAmount(new BigDecimal("10000"));
            payment.setPaymentDate(LocalDate.of(2027, 1, 12));
            payment.setStatus("PAID");
            BigDecimal result = calculator.calculateOutstandingBalance(
                    new BigDecimal("200000"),
                    new BigDecimal("8"),
                    LocalDate.of(2027, 1, 1),
                    List.of(payment),
                    LocalDate.of(2027, 1, 12)
            );

            assertEquals(
                    new BigDecimal("190482.19"),
                    result
            );
            System.out.println("Outstanding Principal: ₹" + result);
        }
    }

    


