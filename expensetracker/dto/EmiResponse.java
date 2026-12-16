package com.expensetracker.dto;

import java.math.BigDecimal;

public class EmiResponse {

    private BigDecimal monthlyEmi;

    public EmiResponse(BigDecimal monthlyEmi) {
        this.monthlyEmi = monthlyEmi;
    }

    public BigDecimal getMonthlyEmi() {
        return monthlyEmi;
    }

    public void setMonthlyEmi(BigDecimal monthlyEmi) {
        this.monthlyEmi = monthlyEmi;
    }
}