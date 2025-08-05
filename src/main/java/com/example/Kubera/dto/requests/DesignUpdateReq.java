package com.example.Kubera.dto.requests;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DesignUpdateReq {
    private String designId;
    private String designName;
    private String designStory;
    private String designDescription;
    private String designCategory;
    private String artistId; // Can be null if not present
    private BigDecimal price;
    private float weight;
    private float carats;
    @JsonIgnore // Add this to prevent serialization issues
    private transient List<MultipartFile> images;
    private boolean isCustom;
}
