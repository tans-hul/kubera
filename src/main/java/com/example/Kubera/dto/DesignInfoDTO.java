package com.example.Kubera.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DesignInfoDTO {
    private UUID designId;
    private String designName;
    private String designStory;
    private String designCategory;
    private String designDescription;

    // Image handling
    private List<String> imagePaths;
    private String primaryImageUrl; // First image as primary
    private List<String> imageUrls; // Full URLs for frontend       consumption

    // Artist Information
    private ArtistInfoDTO artist;

    // Pricing and Specifications
    private BigDecimal price;
    private String formattedPrice; // "₹25,000" for display
    private float weight;
    private String weightDisplay; // "2.5 grams"
    private float carats;
    private String caratsDisplay; // "1.5 ct"

    // Design Type
    private boolean isCustom;
    private String designType; // "Custom" or "Standard" for display
}