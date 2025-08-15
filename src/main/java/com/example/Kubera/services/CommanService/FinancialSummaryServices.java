package com.example.Kubera.services.CommanService;

import com.example.Kubera.Entity.OrderTable;
import com.example.Kubera.Entity.PaymentsTable;
import com.example.Kubera.Helper.FinancialSummary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
@Service
public class FinancialSummaryServices {
    public FinancialSummary calculateFinancialSummary(OrderTable order) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal paidAmount = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal totalServiceCharges = BigDecimal.ZERO;
        BigDecimal totalDeliveryCharges = BigDecimal.ZERO;
        BigDecimal tokenAmount = BigDecimal.ZERO;

        if (order.getPaymentSet() != null) {
            for (PaymentsTable payment : order.getPaymentSet()) {
                totalAmount = totalAmount.add(payment.getTotalAmount() != null ?
                        payment.getTotalAmount() : BigDecimal.ZERO);

                if ("COMPLETED".equals(payment.getPaymentStatus().name())) {
                    paidAmount = paidAmount.add(payment.getTotalAmount() != null ?
                            payment.getTotalAmount() : BigDecimal.ZERO);
                }

                totalTax = totalTax.add(payment.getTax() != null ?
                        payment.getTax() : BigDecimal.ZERO);
                totalServiceCharges = totalServiceCharges.add(payment.getServiceCharges() != null ?
                        payment.getServiceCharges() : BigDecimal.ZERO);
                totalDeliveryCharges = totalDeliveryCharges.add(payment.getDeliveryCharges() != null ?
                        payment.getDeliveryCharges() : BigDecimal.ZERO);
                tokenAmount = tokenAmount.add(payment.getTokenAmount() != null ?
                        payment.getTokenAmount() : BigDecimal.ZERO);
            }
        }

        BigDecimal pendingAmount = totalAmount.subtract(paidAmount);

        return new FinancialSummary(
                totalAmount, paidAmount, pendingAmount, tokenAmount,
                totalServiceCharges, totalDeliveryCharges, totalTax
        );
    }
}
