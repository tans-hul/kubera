package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class DesignUploadReqForCustomOrder {
    private DesignUploadReq designUploadReq;
    private boolean isNewContract = true;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private boolean isExisting;
    private boolean isJewellerGold;
    private String orderDescription;
    private int quantity;
}
