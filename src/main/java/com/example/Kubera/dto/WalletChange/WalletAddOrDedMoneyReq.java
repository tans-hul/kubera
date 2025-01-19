package com.example.Kubera.dto.WalletChange;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletAddOrDedMoneyReq {
    private Long artistId;
    private Long walletId;
    private BigDecimal ammount;
}
