package com.example.Kubera.dto.requests;

import lombok.Data;

import java.util.List;

@Data
public class AgentJewellerOrderReq {
    private Long jewellerId;
    private Long artistId;
    private List<DesignUploadReqForCustomOrder> DesignUploadReqForCustomOrder;

}
