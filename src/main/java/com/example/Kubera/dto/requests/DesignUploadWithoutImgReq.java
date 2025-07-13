package com.example.Kubera.dto.requests;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class DesignUploadWithoutImgReq {
    private String designName;
    private String designStory;
    private String designDescription;
    private String designCategory;
    private String artistId; // Can be null if not present
    private BigDecimal price;
    private float weight;
    private float carats;
    private boolean isCustom;

}
