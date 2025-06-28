package com.example.Kubera.dto.responses;

import lombok.Data;

import java.util.UUID;
@Data
public class ArtistInfoListResponseDTO {
    private String id;
    private String name;
    private String email;
    private String phoneNumber;
}
