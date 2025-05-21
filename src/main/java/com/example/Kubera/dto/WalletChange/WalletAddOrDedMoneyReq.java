package com.example.Kubera.dto.WalletChange;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletAddOrDedMoneyReq {
    private String artistId;
    private String walletId;
    private BigDecimal ammount;
}
