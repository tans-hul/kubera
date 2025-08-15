package com.example.Kubera.Helper;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class FinancialSummary {
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private BigDecimal tokenAmount;
    private BigDecimal serviceCharges;
    private BigDecimal deliveryCharges;
    private BigDecimal tax;
}
