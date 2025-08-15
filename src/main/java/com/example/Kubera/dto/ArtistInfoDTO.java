package com.example.Kubera.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistInfoDTO {
    private UUID artistId;
    private String artistName;
    private String email;
    private String phone;
}
