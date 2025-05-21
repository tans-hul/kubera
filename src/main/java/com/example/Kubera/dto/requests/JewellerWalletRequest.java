package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class JewellerWalletRequest {
    private String jewellerId;
    private String walletId;
    private BigDecimal amount;
}