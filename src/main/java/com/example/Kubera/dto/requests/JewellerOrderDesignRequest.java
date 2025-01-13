package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class JewellerOrderDesignRequest {
    private Long designId;
    private boolean isNewContract;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private boolean isExisting;
    private boolean isJewellerGold;
    private String orderDescription;
    private int quantity;
}
