package com.example.Kubera.dto.requests;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArtistSignupRequest {
    private String name;
    private String username;
    private String password;
    private String email;
    private String address;
    private String phoneNumber;
}
