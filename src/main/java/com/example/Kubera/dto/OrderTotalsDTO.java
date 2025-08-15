package com.example.Kubera.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderTotalsDTO {
    private Double subtotal;
    private Double taxes;
    private Double shippingCharges;
    private Double discounts;
    private Double totalAmount;
    private String currency;
}

