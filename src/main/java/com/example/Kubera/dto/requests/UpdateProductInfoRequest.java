package com.example.Kubera.dto.requests;

import lombok.Data;

@Data
public class UpdateProductInfoRequest {
    private String productId;
    private String orderDescription;
    private int quantity;
    private boolean isExistingDesign;
    private boolean isJewellerGold;
    private boolean isContractDesign;
    private boolean isPaid;
    private boolean isDelivered;
    private boolean isTokenPaid;
    private String orderStatus;
    private boolean isFulfilledSingle;

}
