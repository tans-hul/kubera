package com.example.Kubera.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

@Data
public class JewellerOrderReq {
    private Long jwellerid;
    private Long artistId;
    private Set<JewellerOrderDesignRequest> designIds;
}
