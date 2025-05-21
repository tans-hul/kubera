package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ArtistWalletRequest {
    private String artistId;
    private String walletId;
    private BigDecimal amount;
}