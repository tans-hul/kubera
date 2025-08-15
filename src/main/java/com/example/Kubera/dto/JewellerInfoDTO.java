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
public class JewellerInfoDTO {
    private UUID jewellerId;
    private String businessName;
    private String contactName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
}

