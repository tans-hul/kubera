package com.example.Kubera.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;


@Data
@AllArgsConstructor
public class PaymentInfo {
    private UUID paymentId;
    private String paymentStatus;
}
