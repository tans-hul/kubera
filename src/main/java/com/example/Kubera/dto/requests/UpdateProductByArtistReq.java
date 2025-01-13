package com.example.Kubera.dto.requests;

import lombok.Data;

@Data
public class UpdateProductByArtistReq {
    private Long productId;
    private String orderStatus;
    private boolean isFulfilledSingle;//TODO later removal as it will be automatically updated when status changed to fullfilled


}
