package com.example.Kubera.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class JewellerOrderReq {
    private Long jwellerid;
    private Long artistId;
    private boolean isNewContract;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private boolean isExisting;
    private Long designId;
    private boolean isJewellerGold;
    private String orderDescription;

}
