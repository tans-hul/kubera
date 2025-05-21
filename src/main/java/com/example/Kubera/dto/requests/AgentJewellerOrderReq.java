package com.example.Kubera.dto.requests;

import lombok.Data;

import java.util.List;

@Data
public class AgentJewellerOrderReq {
    private String jewellerId;
    private String artistId;
    private List<DesignUploadReqForCustomOrder> DesignUploadReqForCustomOrder;

}
