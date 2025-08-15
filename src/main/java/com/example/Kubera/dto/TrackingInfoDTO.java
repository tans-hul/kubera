package com.example.Kubera.dto;

import com.example.Kubera.dto.WalletChange.TrackingUpdateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrackingInfoDTO {
    private String trackingNumber;
    private String carrier;
    private String currentStatus;
    private String currentLocation;
    private LocalDateTime lastUpdate;
    private String trackingUrl;
    private List<TrackingUpdateDTO> trackingHistory;
}