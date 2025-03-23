package com.example.Kubera.services;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.custumExceptions.ResourceNotFoundException;
import com.example.Kubera.dto.requests.DesignUploadReq;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.DesignRepository;
import com.example.Kubera.services.CommanService.GoogleCloudSetUp;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.source.InvalidConfigurationPropertyValueException;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DesignService {
    @Autowired
    DesignRepository designRepository;

    @Autowired
    private GoogleCloudSetUp imgStorageService;


    @Autowired
    private ArtistRepository artistRepository;


    public ResponseEntity<?> getList() {
        try {
            List<DesignInfo> designList = designRepository.findAll();

            if (designList.isEmpty()) {
                throw new InvalidConfigurationPropertyValueException("No designs found",designList,"");
            }

            return new ResponseEntity<>(designList, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);

        }
    }
    public DesignInfo findById(Long designId){

        try {
            Optional<DesignInfo> designInfo = designRepository.findById(designId);
            return designInfo.orElseThrow(() -> new ResourceNotFoundException("Design not found with id: " + designId));
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while fetching design with id: " + designId, e);
        }

    }



    public DesignInfo uploadDesign(DesignUploadReq designUploadReq){ DesignInfo designInfo = new DesignInfo();

        designInfo.setDesignName(designUploadReq.getDesignName());
        designInfo.setDesignStory(designUploadReq.getDesignStory());
        designInfo.setDesignDescription(designUploadReq.getDesignDescription());
        designInfo.setPrice(designUploadReq.getPrice());
        designInfo.setWeight(designUploadReq.getWeight());
        designInfo.setCarats(designUploadReq.getCarats());
        //set it in te



        // Set artist if artistId is provided
        if (designUploadReq.getArtistId() != null) {
            ArtistInfo artist = artistRepository.findById(designUploadReq.getArtistId())
                    .orElse(null);
            designInfo.setArtist(artist);
        }
        DesignInfo retDesign = designRepository.save(designInfo);

        // Handle image uploads if any
        List<String> imagePaths = new ArrayList<>();
        if (designUploadReq.getImages() != null && !designUploadReq.getImages().isEmpty()) {
            for (MultipartFile file : designUploadReq.getImages()) {
                if (!file.isEmpty()) {
                    // Save file to storage (implement your file storage logic)
                    String imagePath = null;
                    try {
                        imagePath = imgStorageService.uploadImage(file, designUploadReq.getArtistId(), retDesign.getId() , file.getOriginalFilename());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    imagePaths.add(imagePath);
                }
            }
        }
        retDesign.setImagePaths(imagePaths);

        // Save the design
        return designRepository.save(retDesign);
    }




    public ResponseEntity<?> uplpoadImages(Long designId, List<MultipartFile> images) {
        try {
            // Validate input parameters
            if (designId == null) {
                return ResponseEntity.badRequest().body("Design ID cannot be null");
            }
            if (images == null || images.isEmpty()) {
                return ResponseEntity.badRequest().body("No images provided for upload");
            }

            // Find design
            DesignInfo design = findById(designId);
            List<String> imagePaths = new ArrayList<>();

            // Process each image
            for (MultipartFile image : images) {
                if (image.isEmpty()) {
                    return ResponseEntity.badRequest().body("One or more files are empty");
                }

                String fileName = imgStorageService.uploadImage(image ,design.getArtist().getId(), designId , image.getOriginalFilename());
                imagePaths.add(fileName);
            }

            // Update and save design
            design.setImagePaths(imagePaths);
            DesignInfo savedDesign = designRepository.save(design);

            return ResponseEntity.ok(savedDesign);

        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Design not found with id: " + designId);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Database error while saving design");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }
    public ResponseEntity<?> getDesignWithImages(Long designId){
        try {
            DesignInfo design = designRepository.findById(designId)
                    .orElseThrow(() -> new ResourceNotFoundException("Design not found with id: " + designId));
            return ResponseEntity.ok(design);

        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Resource Not found : " +e.getMessage());
        }
    }

    public ResponseEntity<?> getImage(Long designId,String fileName){


        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG) // Adjust based on your image type
                .body("resource");
    }
}
