package com.example.Kubera.Entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "design_info", indexes = {
        @Index(name = "idx_design_artist", columnList = "artist_id")
})
@Data
public class DesignInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(name = "design_name", nullable = false)
    private String designName;

    @Column(name = "design_story", columnDefinition = "TEXT")
    private String designStory;

    @Column(name = "design_category", columnDefinition = "TEXT")
    private String designCategory;

    @Column(name = "design_description", columnDefinition = "TEXT")
    private String designDescription;

    @ElementCollection
    @CollectionTable(name = "design_images", joinColumns = @JoinColumn(name = "design_id"))
    @Column(name = "image_path")
    private List<String> imagePaths = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "artist_id", columnDefinition = "uuid")
    private ArtistInfo artist;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "approx_weight")
    private float weight;

    @Column(name = "carats")
    private float carats;

    @Column(name = "is_custom", columnDefinition = "boolean default false")
    private boolean isCustom = false;
}