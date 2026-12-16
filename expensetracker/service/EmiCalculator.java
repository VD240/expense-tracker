package com.expensetracker.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.expensetracker.entity.EmiPayment;

@Service
public class EmiCalculator {

    // 1. Calculate monthly EMI
    public BigDecimal calculateEmi(
            BigDecimal principal,
            BigDecimal annualInterestRate,
            int tenureMonths) {

        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Principal must be greater than zero");
        }

        if (annualInterestRate == null ||
                annualInterestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Interest rate cannot be negative");
        }

        if (tenureMonths <= 0) {
            throw new IllegalArgumentException(
                    "Tenure must be greater than zero");
        }

        MathContext mc = MathContext.DECIMAL128;

        BigDecimal monthlyRate = annualInterestRate.divide(
                BigDecimal.valueOf(1200), mc);

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(
                    BigDecimal.valueOf(tenureMonths),
                    2,
                    RoundingMode.HALF_UP);
        }

        BigDecimal factor = BigDecimal.ONE
                .add(monthlyRate)
                .pow(tenureMonths, mc);

        BigDecimal numerator = principal
                .multiply(monthlyRate, mc)
                .multiply(factor, mc);

        BigDecimal denominator = factor.subtract(BigDecimal.ONE);

        return numerator.divide(
                denominator, 2, RoundingMode.HALF_UP);
    }

    // 2. Original outstanding principal calculation
    public BigDecimal calculateOutstandingPrincipal(
            BigDecimal principal,
            BigDecimal annualInterestRate,
            BigDecimal monthlyEmi,
            int paidInstallments) {

        if (paidInstallments < 0) {
            throw new IllegalArgumentException(
                    "Paid installments cannot be negative");
        }

        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0
                || monthlyEmi == null
                || monthlyEmi.compareTo(BigDecimal.ZERO) <= 0
                || annualInterestRate == null
                || annualInterestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid loan values");
        }

        if (paidInstallments == 0) {
            return principal.setScale(2, RoundingMode.HALF_UP);
        }

        MathContext mc = MathContext.DECIMAL128;

        BigDecimal monthlyRate = annualInterestRate.divide(
                BigDecimal.valueOf(1200), mc);

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal balance = principal.subtract(
                    monthlyEmi.multiply(
                            BigDecimal.valueOf(paidInstallments), mc));

            return balance.max(BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal factor = BigDecimal.ONE.add(monthlyRate)
                .pow(paidInstallments, mc);

        BigDecimal interestGrowth = principal.multiply(factor, mc);

        BigDecimal paymentFactor = factor.subtract(BigDecimal.ONE)
                .divide(monthlyRate, mc);

        BigDecimal paidValue = monthlyEmi.multiply(paymentFactor, mc);

        BigDecimal balance = interestGrowth.subtract(paidValue);

        return balance.max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // 3. New calculation using actual payment dates and amounts
    public BigDecimal calculateOutstandingBalance(
            BigDecimal principal,
            BigDecimal annualInterestRate,
            LocalDate startDate,
            List<EmiPayment> payments,
            LocalDate asOfDate) {

        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0
                || annualInterestRate == null
                || annualInterestRate.compareTo(BigDecimal.ZERO) < 0
                || startDate == null
                || payments == null
                || asOfDate == null
                || asOfDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "Invalid loan or payment details");
        }

        MathContext mc = MathContext.DECIMAL128;

        BigDecimal dailyRate = annualInterestRate.divide(
                BigDecimal.valueOf(36500), mc);

        BigDecimal balance = principal;
        BigDecimal accruedInterest = BigDecimal.ZERO;

        LocalDate lastDate = startDate;

        List<EmiPayment> sortedPayments = payments.stream()
                .filter(p -> "PAID".equalsIgnoreCase(p.getStatus()))
                .filter(p -> p.getPaymentDate() != null)
                .filter(p -> !p.getPaymentDate().isAfter(asOfDate))
                .sorted(Comparator.comparing(EmiPayment::getPaymentDate))
                .toList();

        for (EmiPayment payment : sortedPayments) {

            if (payment.getPaymentDate().isBefore(lastDate)) {
                throw new IllegalArgumentException(
                        "Invalid payment date");
            }

            long days = ChronoUnit.DAYS.between(
                    lastDate, payment.getPaymentDate());

            BigDecimal interest = balance
                    .multiply(dailyRate, mc)
                    .multiply(BigDecimal.valueOf(days), mc);

            accruedInterest = accruedInterest.add(interest, mc);

            BigDecimal paymentAmount = payment.getAmount();

            if (paymentAmount == null
                    || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Invalid payment amount");
            }

            if (paymentAmount.compareTo(accruedInterest) <= 0) {

                accruedInterest = accruedInterest.subtract(
                        paymentAmount, mc);

            } else {

                BigDecimal principalPayment = paymentAmount.subtract(
                        accruedInterest, mc);

                accruedInterest = BigDecimal.ZERO;

                balance = balance.subtract(
                        principalPayment, mc)
                        .max(BigDecimal.ZERO);
            }

            lastDate = payment.getPaymentDate();
        }

        long remainingDays = ChronoUnit.DAYS.between(
                lastDate, asOfDate);

        BigDecimal finalInterest = balance
                .multiply(dailyRate, mc)
                .multiply(BigDecimal.valueOf(remainingDays), mc);

        accruedInterest = accruedInterest.add(finalInterest, mc);

        return balance.setScale(2, RoundingMode.HALF_UP);
    }
}