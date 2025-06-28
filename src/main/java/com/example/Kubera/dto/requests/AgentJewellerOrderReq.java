package com.example.Kubera.dto.requests;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AgentJewellerOrderReq {
    private String jewellerId;
    private String artistId;
    private List<DesignUploadReqForCustomOrder> designUploadReqForCustomOrder;
}
