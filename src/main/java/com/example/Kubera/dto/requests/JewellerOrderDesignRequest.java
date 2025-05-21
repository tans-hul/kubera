package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;
//THis is made for single design order we have to make or check if pacing multiple order is there

@Data
public class JewellerOrderDesignRequest {
    private String designId;
    private boolean isNewContract;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private boolean isExisting;
    private boolean isJewellerGold;
    private String orderDescription;
    private int quantity;
}