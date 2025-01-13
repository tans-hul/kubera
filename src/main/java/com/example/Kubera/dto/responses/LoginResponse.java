package com.example.Kubera.dto.responses;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String username;
    private String name;
    private String email;
    private String role;
    private String tokenType;
}