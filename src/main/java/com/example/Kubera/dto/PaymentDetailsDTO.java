package com.example.Kubera.dto;

import com.example.Kubera.constants.enums.PaymentMethod;
import com.example.Kubera.constants.enums.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDetailsDTO {
    private UUID paymentId;
    private Double amount;
    private String paymentType; // "TOKEN", "FULL", "PARTIAL"
//    @Column(name = "payment_method")
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod; // "CARD", "UPI", "CASH", etc.
//    @Column(name = "payment_status")
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus; // "PENDING", "COMPLETED", "FAILED"
    private LocalDateTime paymentDate;
    private String transactionId;
    private String notes;
}