package com.example.Kubera.controllers;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.custumExceptions.DatabaseOperationException;
import com.example.Kubera.custumExceptions.ResourceNotFoundException;
import com.example.Kubera.custumExceptions.ServiceException;
import com.example.Kubera.dto.requests.UpdateProductByArtistReq;
import com.example.Kubera.services.ArtistService;
import com.example.Kubera.services.ProductInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/artist")
@CrossOrigin(origins = "*")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @Autowired
    private ProductInfoService productInfoService;

    @PutMapping("/updateproduct")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<?> updateProductInfo(@RequestBody UpdateProductByArtistReq updateProductByArtistReq){
        ProductInfo updatedProductInfo = artistService.getUpdatedProductInfoFromUpdateProdReq(updateProductByArtistReq);
        assert updatedProductInfo != null;
        return productInfoService.editProduct(updatedProductInfo);

    }

    @PostMapping("/get-artistInfo")
    @PreAuthorize("hasRole('ARTIST') or hasRole('AGENT')")
    public ResponseEntity<?> getArtistInfo(@RequestBody String username){
        try {
            ArtistInfo artistInfo = artistService.findByUsername(username);
            return new ResponseEntity<>(artistInfo, HttpStatus.OK);
        } catch (ResourceNotFoundException e) {
            // Handle case when artist is not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Artist not found: " + e.getMessage());
        } catch (DatabaseOperationException e) {
            // Handle database errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Database error: " + e.getMessage());
        } catch (ServiceException e) {
            // Handle other service-related errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Service error: " + e.getMessage());
        } catch (Exception e) {
            // Generic exception handler for unexpected errors
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }


}
