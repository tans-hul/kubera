package com.example.Kubera.services;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.ArtistWallet;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Security.JwtUtil;
import com.example.Kubera.dto.requests.AgentSignupRequest;
import com.example.Kubera.dto.requests.ArtistSignupRequest;
import com.example.Kubera.dto.requests.JewellerSignupRequest;
import com.example.Kubera.dto.requests.LoginRequest;
import com.example.Kubera.dto.responses.ApiResponse;
import com.example.Kubera.dto.responses.AuthResponse;
import com.example.Kubera.dto.responses.LoginResponse;
import com.example.Kubera.dto.responses.ProfileResponse;
import com.example.Kubera.repositories.AgentRepository;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.ArtistWalletRepository;
import com.example.Kubera.repositories.JewellerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);


    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private JewellerRepository jewellerRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private ArtistWalletRepository artistWalletRepository;

    @Autowired
    private JewellerService jewellerService;

    public ResponseEntity<?> registerAgent(AgentSignupRequest request) {
        if (agentRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        AgentInfo agent = new AgentInfo();
        agent.setName(request.getName());
        agent.setUsername(request.getUsername());
        agent.setPassword(passwordEncoder.encode(request.getPassword()));
        agent.setEmail(request.getEmail());
        agent.setAddress(request.getAddress());
        agent.setPhoneNumber(request.getPhoneNumber());
        agentRepository.save(agent);

        String token = jwtUtil.generateToken(agent.getUsername());
        return ResponseEntity.ok(new AuthResponse(token));
    }
    @Transactional
    public ResponseEntity<?> registerJeweller(JewellerSignupRequest request) {
        // Get current agent from security context
        String agentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("Security Context Holder: " + SecurityContextHolder.getContext().toString());
        logger.info("Agent username: " + agentUsername);
        AgentInfo agent = agentRepository.findByUsername(agentUsername)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        JewellersInfo jeweller = new JewellersInfo();
        jeweller.setName(request.getName());
        jeweller.setUsername(request.getUsername());
        jeweller.setPassword(passwordEncoder.encode(request.getPassword()));
        jeweller.setEmail(request.getEmail());
        jeweller.setAddress(request.getAddress());
        jeweller.setPhoneNumber(request.getPhoneNumber());//TODO:create a phone number validator
        jeweller.setAgent(agent);

        jewellerRepository.save(jeweller);
        jewellerService.assignWalletToJeweller(jeweller);
        return ResponseEntity.ok("Jeweller registered successfully");
    }

    @Transactional
    public ResponseEntity<?> registerArtist(ArtistSignupRequest request){
        String agentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        AgentInfo agent = agentRepository.findByUsername(agentUsername)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        ArtistInfo artist  = new ArtistInfo();
        artist.setAddress(request.getAddress());
        artist.setEmail(request.getEmail());
        artist.setName(request.getName());
        artist.setPhoneNumber(request.getPhoneNumber());
        artist.setUsername(request.getUsername());
        artist.setPassword(passwordEncoder.encode(request.getPassword()));
        artist.setAgent(agent);

        ArtistInfo retArtist = artistRepository.save(artist);
        //call wallet to add wallet to artist
        logger.info(retArtist.getId().toString());
        ArtistWallet artistWallet = new ArtistWallet();
        artistWallet.setArtist(retArtist);
        artistWallet.setBalance(new BigDecimal(0));
        //set Bank account later in next step after the artist wallet is set
        ArtistWallet retWallet = artistWalletRepository.save(artistWallet);


        retArtist.setArtistWallet(retWallet);
        artistRepository.save(retArtist);
        return ResponseEntity.ok("Artist registered successfully");
    }

    // Similar method for Artist registration

    public ResponseEntity<?> login(LoginRequest request) {
        // Implement login logic for all types of users
        // Check credentials and generate JWT token
        try {
            // First check if it's an agent
            Optional<AgentInfo> agent = agentRepository.findByUsername(request.getUsername());
            if (agent.isPresent()) {
                return authenticateUser(agent.get(), request.getPassword(), "ROLE_AGENT");
            }

            // Check if it's a jeweller
            Optional<JewellersInfo> jeweller = jewellerRepository.findByUsername(request.getUsername());
            if (jeweller.isPresent()) {
                return authenticateUser(jeweller.get(), request.getPassword(), "ROLE_JEWELLER");
            }

            // Check if it's an artist
            Optional<ArtistInfo> artist = artistRepository.findByUsername(request.getUsername());
            if (artist.isPresent()) {
                return authenticateUser(artist.get(), request.getPassword(), "ROLE_ARTIST");
            }

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid username or password"));

        } catch (Exception e) {
//            lo("Login error: ", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "An error occurred during login"));
        }
    }
    private ResponseEntity<?> authenticateUser(Object user, String rawPassword, String role) {
        String storedPassword = "";
        String username = "";
        String name = "";
        String email = "";

        if (user instanceof AgentInfo) {
            AgentInfo agent = (AgentInfo) user;
            storedPassword = agent.getPassword();
            username = agent.getUsername();
            name = agent.getName();
            email = agent.getEmail();
        } else if (user instanceof JewellersInfo) {
            JewellersInfo jeweller = (JewellersInfo) user;
            storedPassword = jeweller.getPassword();
            username = jeweller.getUsername();
            name = jeweller.getName();
            email = jeweller.getEmail();
        } else if (user instanceof ArtistInfo) {
            ArtistInfo artist = (ArtistInfo) user;
            storedPassword = artist.getPassword();
            username = artist.getUsername();
            name = artist.getName();
            email = artist.getEmail();
        }

        if (passwordEncoder.matches(rawPassword, storedPassword)) {
            String token = jwtUtil.generateToken(username);

            LoginResponse response = LoginResponse.builder()
                    .token(token)
                    .username(username)
                    .name(name)
                    .email(email)
                    .role(role)
                    .tokenType("Bearer")
                    .build();

            return ResponseEntity.ok(response);
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse(false, "Invalid username or password"));
    }
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        logger.info("Fetching profile for user: {}", username);

        // Check each repository for the user
        Optional<AgentInfo> agent = agentRepository.findByUsername(username);
        if (agent.isPresent()) {
            return buildProfileResponse(agent.get(), "ROLE_AGENT");
        }

        Optional<JewellersInfo> jeweller = jewellerRepository.findByUsername(username);
        if (jeweller.isPresent()) {
            return buildProfileResponse(jeweller.get(), "ROLE_JEWELLER");
        }

        Optional<ArtistInfo> artist = artistRepository.findByUsername(username);
        if (artist.isPresent()) {
            return buildProfileResponse(artist.get(), "ROLE_ARTIST");
        }

        logger.error("Profile not found for username: {}", username);
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse(false, "Profile not found"));
    }

    private ResponseEntity<?> buildProfileResponse(Object user, String role) {
        ProfileResponse profile;

        if (user instanceof AgentInfo agent) {
            profile = ProfileResponse.builder()
                    .id(agent.getId().toString())
                    .username(agent.getUsername())
                    .name(agent.getName())
                    .email(agent.getEmail())
                    .phoneNumber(agent.getPhoneNumber())
                    .address(agent.getAddress())
                    .role(role)
                    .build();
        } else if (user instanceof JewellersInfo jeweller) {
            profile = ProfileResponse.builder()
                    .id(jeweller.getId().toString())
                    .username(jeweller.getUsername())
                    .name(jeweller.getName())
                    .email(jeweller.getEmail())
                    .phoneNumber(jeweller.getPhoneNumber())
                    .address(jeweller.getAddress())
                    .role(role)
                    .build();
        } else if (user instanceof ArtistInfo artist) {
            profile = ProfileResponse.builder()
                    .id(artist.getId().toString())
                    .username(artist.getUsername())
                    .name(artist.getName())
                    .email(artist.getEmail())
                    .phoneNumber(artist.getPhoneNumber())
                    .address(artist.getAddress())
                    .role(role)
                    .build();
        } else {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Invalid user type"));
        }

        return ResponseEntity.ok(profile);
    }

}

