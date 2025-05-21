package com.example.Kubera.dto.requests;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class DesignUploadReq {
    private String designName;
    private String designStory;
    private String designDescription;
    private String designCategory;
    private String artistId; // Can be null if not present
    private BigDecimal price;
    private float weight;
    private float carats;
    private List<MultipartFile> images = new ArrayList<>();
    private boolean isCustom;
}
