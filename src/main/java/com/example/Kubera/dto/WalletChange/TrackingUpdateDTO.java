package com.example.Kubera.dto.WalletChange;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrackingUpdateDTO {
    private LocalDateTime timestamp;
    private String location;
    private String status;
    private String description;
    private boolean isCompleted;
}

