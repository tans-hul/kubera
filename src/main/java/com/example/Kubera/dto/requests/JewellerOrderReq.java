package com.example.Kubera.dto.requests;

import lombok.Data;

import java.util.Set;

@Data
public class JewellerOrderReq {
    private Long jwellerid;
    private Long artistId;
    private Set<JewellerOrderDesignRequest> designIds;
}
