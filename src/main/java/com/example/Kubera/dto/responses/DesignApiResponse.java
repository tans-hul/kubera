package com.example.Kubera.dto.responses;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DesignApiResponse {
    private String id;
    private String designName;
    private String designStory;
    private String designDescription;
    private String designCategory;
    private String designerName;
    private BigDecimal price;
    private BigDecimal makingCharges;
    private float weight;
    private float carats;
    private List<String> imagePaths = new ArrayList<>();

}
