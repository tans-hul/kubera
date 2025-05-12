package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ArtistWalletRequest {
    private Long artistId;
    private Long walletId;
    private BigDecimal amount;
}