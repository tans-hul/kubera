package com.example.Kubera.dto.requests;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class JewellerOrderReq {
    private String jwellerid;
    private String artistId;
    private List<JewellerOrderDesignRequest> designIds;
}
