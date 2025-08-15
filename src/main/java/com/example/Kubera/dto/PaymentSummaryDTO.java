package com.example.Kubera.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentSummaryDTO {
    private Double totalAmount;
    private Double paidAmount;
    private Double pendingAmount;
    private Double tokenAmount;
    private boolean isFullyPaid;
    private String nextPaymentDue;
}
