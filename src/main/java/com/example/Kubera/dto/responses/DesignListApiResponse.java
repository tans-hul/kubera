package com.example.Kubera.dto.responses;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class DesignListApiResponse {

    private String id;
    private String designName;
    private List<String> imagesPaths;
    private String designerName;
    private String designCategory;
    private String designDescription;
    private BigDecimal price;

}
