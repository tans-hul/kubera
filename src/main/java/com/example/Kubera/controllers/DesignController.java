package com.example.Kubera.controllers;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.Security.JwtUtil;
import com.example.Kubera.dto.DesignInfoDTO;
import com.example.Kubera.dto.requests.DesignUpdateReq;
import com.example.Kubera.dto.requests.DesignUploadReq;
import com.example.Kubera.services.ArtistService;
import com.example.Kubera.services.CommanService.CustomUserDetailsService;
import com.example.Kubera.services.DesignService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/design")
public class DesignController {

    private final static Logger logger = LoggerFactory.getLogger(DesignController.class);
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    DesignService designService;
    @Autowired
    private ArtistService artistService;

    @GetMapping("/")
    public ResponseEntity<?> getDesigns(){
        return designService.getList();
    }




    @PostMapping("/{designId}/images")
    public ResponseEntity<?> uploadImages(
            @PathVariable String designId,
            @RequestParam("images") List<MultipartFile> images) {

        return designService.uplpoadImages(designId,images);
    }


    @GetMapping("/{designId}")
    public ResponseEntity<?> getDesignWithImages(@PathVariable String designId) {
        return designService.getDesignWithImages(designId);
    }

    @PostMapping(value = "/post" ,consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ARTIST') or hasRole('AGENT')")
    public ResponseEntity<?> uploadNewDesign(@ModelAttribute DesignUploadReq designUploadReq,
                                             @RequestHeader("Authorization") String authHeader) {
        try {
            logger.info("Uploading new design: {}", designUploadReq);
            // Validate the request if needed
            if (designUploadReq.getDesignName() == null || designUploadReq.getDesignName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Design name is required");
            }
            String username = extractUsernameFromAuthHeader(authHeader);
            // Check if artistId is null and current user is an ARTIST
            if (designUploadReq.getArtistId() == null) {
                // Check user role from token or database
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                if (userDetails.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ARTIST"))) {

                    ArtistInfo artist = artistService.findByUsername(username);
                    designUploadReq.setArtistId(artist.getId().toString());
                }
            }

            // Call the service to handle the design upload
            DesignInfo savedDesign = designService.uploadDesign(designUploadReq,false);

            // Return success response with the saved design ID
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Design uploaded successfully",
                            "designId", savedDesign.getId()
                    ));
        } catch (IllegalArgumentException e) {
            // Handle validation errors
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Log the error
            // Return error response
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload design: " + e.getMessage());
        }
    }



    @PostMapping(value = "/update" ,consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ARTIST') or hasRole('AGENT')")
    public ResponseEntity<?> updateDesign(@ModelAttribute DesignUpdateReq designUpdateReq,
                                             @RequestHeader("Authorization") String authHeader) {
        try {
            logger.info("Uploading new design: {}", designUpdateReq);
            // Validate the request if needed
            if (designUpdateReq.getDesignName() == null || designUpdateReq.getDesignName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Design name is required");
            }
            String username = extractUsernameFromAuthHeader(authHeader);
            // Check if artistId is null and current user is an ARTIST
            if (designUpdateReq.getArtistId() == null) {
                // Check user role from token or database
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                if (userDetails.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ARTIST"))) {

                    ArtistInfo artist = artistService.findByUsername(username);
                    designUpdateReq.setArtistId(artist.getId().toString());
                }
            }

            // Call the service to handle the design upload
            DesignInfo savedDesign = designService.updateDesign(designUpdateReq,false);

            // Return success response with the saved design ID
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Design uploaded successfully",
                            "designId", savedDesign.getId()
                    ));
        } catch (IllegalArgumentException e) {
            // Handle validation errors
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Log the error
            // Return error response
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload design: " + e.getMessage());
        }
    }


    @DeleteMapping(value = "/{designId}")
    @PreAuthorize("hasRole('ARTIST') or hasRole('AGENT')")
    public ResponseEntity<?> deleteDesign(@PathVariable String designId,
                                          @RequestHeader("Authorization") String authHeader) {
        try {
            logger.info("Deleting design with ID: {}", designId);
            String username = extractUsernameFromAuthHeader(authHeader);
            //check if design belongs to the artist or agent
            boolean isAuthorized = false;
            // check if design Id belongs to artist
            DesignInfo designInfo = designService.getDesignById(designId);
            if(designInfo.getArtist().getUsername().equals(username)  || designInfo.getArtist().getAgent().getUsername().equals(username)){
                isAuthorized = true;
            }
            if (!isAuthorized) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not authorized to delete this design");
            }
            else {
                return designService.deleteDesignById(designId);
            }

        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete design: " + e.getMessage());
        }

    }


    private String extractUsernameFromAuthHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid Authorization header");
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix
        return jwtUtil.extractUsername(token);
    }


//    @PostMapping("/design/Post")
//    @PreAuthorize("hasRole('ARTIST') or hasRole('AGENT')")
//    public  ResponseEntity<?> uploadNewDesign(@RequestParam DesignUploadReq designUploadReq){
//            try {
//                // Validate the request if needed
//                if (designUploadReq.getDesignName() == null || designUploadReq.getDesignName().trim().isEmpty()) {
//                    return ResponseEntity.badRequest().body("Design name is required");
//                }
//
//                // Call the service to handle the design upload
//                DesignInfo savedDesign = designService.uploadDesign(designUploadReq);
//
//                // Return success response with the saved design ID
//                return ResponseEntity.status(HttpStatus.CREATED)
//                        .body(Map.of(
//                                "message", "Design uploaded successfully",
//                                "designId", savedDesign.getId()
//                        ));
//            } catch (IllegalArgumentException e) {
//                // Handle validation errors
//                return ResponseEntity.badRequest().body(e.getMessage());
//            } catch (Exception e) {
//                // Log the error
//                // Return error response
//                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                        .body("Failed to upload design: " + e.getMessage());
//            }
//        }
    }


