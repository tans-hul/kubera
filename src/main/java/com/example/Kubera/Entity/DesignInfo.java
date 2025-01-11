package com.example.Kubera.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "design_info")
@Data
public class DesignInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "design_name", nullable = false)
    private String designName;

    @Column(name = "design_story", columnDefinition = "TEXT")
    private String designStory;

    @Column(name = "design_description", columnDefinition = "TEXT")
    private String designDescription;

    @ElementCollection
    @CollectionTable(name = "design_images", joinColumns = @JoinColumn(name = "design_id"))
    @Column(name = "image_path")
    private List<String> images = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "artist_id")
    private ArtistInfo artist;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "approx_weight")
    private float weight;

    @Column(name = "carats")
    private float carats;
    // Getters, setters, and constructors
}