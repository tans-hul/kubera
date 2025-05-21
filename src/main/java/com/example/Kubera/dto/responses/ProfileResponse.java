package com.example.Kubera.dto.responses;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProfileResponse {
    private String id;
    private String username;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private String role;
}