package com.example.Kubera.controllers;

import com.example.Kubera.dto.requests.AgentSignupRequest;
import com.example.Kubera.dto.requests.ArtistSignupRequest;
import com.example.Kubera.dto.requests.JewellerSignupRequest;
import com.example.Kubera.dto.requests.LoginRequest;
import com.example.Kubera.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired private AuthService authService;

    @PostMapping("/agent/signup") public ResponseEntity<?> signupAgent(@RequestBody AgentSignupRequest request) {
        return authService.registerAgent(request);
    }

    @PostMapping("/jeweller/signup")
        @PreAuthorize("hasRole('AGENT')")
        public ResponseEntity<?> signupJeweller(@RequestBody JewellerSignupRequest request) {
        return authService.registerJeweller(request);
    }
        @PostMapping("/artist/signup")
       @PreAuthorize("hasRole('AGENT')")
        public ResponseEntity<?> signupArtist(@RequestBody ArtistSignupRequest request) {
           return authService.registerArtist(request);
       }
        @PostMapping("/login")
        public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
