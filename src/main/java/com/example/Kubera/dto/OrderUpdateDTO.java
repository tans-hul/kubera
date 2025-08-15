package com.example.Kubera.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderUpdateDTO {
    private LocalDateTime timestamp;
    private String status;
    private String description;
    private String updatedBy; // "SYSTEM", "JEWELLER", "ARTIST"
    private String location;
    private boolean isCompleted;
}