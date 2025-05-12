package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class JewellerWalletRequest {
    private Long jewellerId;
    private Long walletId;
    private BigDecimal amount;
}