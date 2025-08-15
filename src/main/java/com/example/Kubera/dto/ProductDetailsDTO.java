package com.example.Kubera.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetailsDTO {
    private UUID productId;
    private String orderDescription;

    // Design Information
    private DesignInfoDTO design;

    // Product Flags
    private boolean isContractDesign;
    private boolean isJewellerGold;
    private boolean isExistingDesign;

    // Product Status
    private boolean isPaid;
    private boolean isTokenPaid;
    private String orderStatus;
    private boolean isFulfilledSingle;

    // Product Payment
    private PaymentDetailsDTO payment;

    // Product Specifications (if needed)
    private String weight;
    private String material;
    private String dimensions;
    private Double estimatedPrice;
}
