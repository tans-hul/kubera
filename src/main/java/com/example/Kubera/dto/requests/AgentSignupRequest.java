package com.example.Kubera.dto.requests;

import lombok.Data;
import lombok.Setter;

@Data
@Setter
public class AgentSignupRequest {
    private String name;
    private String username;
    private String password;
    private String email;
    private String address;
    private String phoneNumber;

    public String getName() {
        return this.name;
    }

    public String getUsername() {
        return this.username;
    }

    public String getPassword() {
        return this.password;
    }

    public String getEmail() {
        return this.email;
    }

    public String getAddress() {
        return this.address;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }
}

