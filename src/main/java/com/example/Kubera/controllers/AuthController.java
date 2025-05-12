package com.example.Kubera.controllers;

import com.example.Kubera.dto.requests.AgentSignupRequest;
import com.example.Kubera.dto.requests.ArtistSignupRequest;
import com.example.Kubera.dto.requests.JewellerSignupRequest;
import com.example.Kubera.dto.requests.LoginRequest;
import com.example.Kubera.dto.responses.ApiResponse;
import com.example.Kubera.services.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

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

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            logger.warn("Authentication token is missing or invalid");
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Unauthorized"));
        }
        return authService.getProfile(authentication);
    }
}
