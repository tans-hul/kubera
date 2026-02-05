package com.example.Kubera.services;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.constants.DesignConstant;
import com.example.Kubera.custumExceptions.ResourceNotFoundException;
import com.example.Kubera.dto.DesignInfoDTO;
import com.example.Kubera.dto.requests.DesignImgUploadReq;
import com.example.Kubera.dto.requests.DesignUpdateReq;
import com.example.Kubera.dto.requests.DesignUploadReq;
import com.example.Kubera.dto.requests.DesignUploadWithoutImgReq;
import com.example.Kubera.dto.responses.DesignListApiResponse;
import com.example.Kubera.dto.responses.DesignUploadReqWithoutImgRes;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.DesignRepository;
import com.example.Kubera.services.CommanService.GoogleCloudSetUp;
import com.example.Kubera.services.CommanService.MinioFileServices;
import com.example.Kubera.services.CommanService.Utilities;
import com.example.Kubera.services.interfaces.CloudBucketStorage;
import io.minio.MinioClient;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.source.InvalidConfigurationPropertyValueException;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponse;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.stream.Collectors;

@Service
public class DesignService {
    private static final Logger logger = LoggerFactory.getLogger(DesignService.class);

    @Value("${app.isGoogleCloudStorageEnabled}")
    private String isGoogleCloudStorageEnabled;

    // the codebase uses `imgStorageService` in methods; expose that name and wire implementations via Spring
    private CloudBucketStorage imgStorageService;

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private GoogleCloudSetUp googleCloudSetUp;

    @Autowired
    private MinioFileServices minioFileServices;

    @Autowired
    private DesignRepository designRepository;

    @PostConstruct
    private void initImageStorageService() {
        // Defensive: treat null/empty as false
        boolean useGcs = false;
        try {
            useGcs = Boolean.parseBoolean(isGoogleCloudStorageEnabled);
        } catch (Exception e) {
            logger.warn("Invalid value for app.isGoogleCloudStorageEnabled: {}. Defaulting to false.", isGoogleCloudStorageEnabled);
        }

        if (useGcs) {
            this.imgStorageService = googleCloudSetUp;
            logger.info("Image storage initialized to GoogleCloudSetUp");
        } else {
            this.imgStorageService = minioFileServices;
            logger.info("Image storage initialized to MinioFileServices");
        }
    }


    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private ArtistService artistService;

    @Autowired
    private Utilities utils;

    public ResponseEntity<?> getList() {
        try {
            List<DesignInfo> designList = designRepository.findAllNonCustomDesigns();
            // Check if design is custom


            // Map DesignInfo to DesignListApiResponse
            List<DesignListApiResponse> designListApiResponse = designList.stream()
                    .map(design -> {
                        DesignListApiResponse response = new DesignListApiResponse();
                        response.setId(design.getId().toString());
                        response.setDesignName(design.getDesignName());
                        response.setImagesPaths(design.getImagePaths());
                        response.setDesignCategory(design.getDesignCategory());
                        response.setPrice(design.getPrice());
                        response.setDesignDescription(design.getDesignDescription());
                        // Get designer name from artist if available
                        if (design.getArtist() != null) {
                            response.setDesignerName(design.getArtist().getName()); // Assuming ArtistInfo has getName() method
                        }

                        return response;
                    })
                    .collect(Collectors.toList());

            return new ResponseEntity<>(designListApiResponse, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);

        }
    }
    private DesignInfo findById(String designId){

        try {
            Optional<DesignInfo> designInfo = designRepository.findById(UUID.fromString(designId));
            return designInfo.orElseThrow(() -> new ResourceNotFoundException("Design not found with id: " + designId));
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while fetching design with id: " + designId, e);
        }

    }
    public DesignInfo getDesignById(String designId) {
        try {
            DesignInfo designInfo = findById(designId);

            return designInfo;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error while fetching design with id: " + designId, e);
        }
    }
    public DesignInfoDTO buildDesignInfoDTO(DesignInfo design) {
        if (design == null) {
            return null;
        }

        return DesignInfoDTO.builder()
                .designId(design.getId())
                .designName(design.getDesignName())
                .designStory(design.getDesignStory())
                .designCategory(design.getDesignCategory())
                .designDescription(design.getDesignDescription())
                .imagePaths(design.getImagePaths())
                .primaryImageUrl(design.getImagePaths().getFirst())
                .imageUrls(design.getImagePaths())
                .artist(artistService.buildArtistInfoDTO(design.getArtist()))
                .price(design.getPrice())
                .formattedPrice(utils.formatCurrency(design.getPrice()))
                .weight(design.getWeight())
                .weightDisplay(utils.formatWeightInfo(design.getWeight()))
                .carats(design.getCarats())
                .caratsDisplay(utils.formatCaratsInfo(design.getCarats()))
                .isCustom(design.isCustom())
                .designType(design.isCustom() ? "Custom" : "Standard")
                .build();
    }




    public DesignInfo uploadDesign(DesignUploadReq designUploadReq, boolean isCustom) {
        logger.info("Starting uploadDesign: designName={}, isCustom={}",
                designUploadReq.getDesignName(), isCustom);
        DesignInfo designInfo = new DesignInfo();

        designInfo.setDesignName(designUploadReq.getDesignName());
        designInfo.setDesignStory(designUploadReq.getDesignStory());
        designInfo.setDesignDescription(designUploadReq.getDesignDescription());
        designInfo.setPrice(designUploadReq.getPrice());
        designInfo.setWeight(designUploadReq.getWeight());
        designInfo.setCarats(designUploadReq.getCarats());
        designInfo.setDesignCategory(designUploadReq.getDesignCategory());
        designInfo.setCustom(isCustom);

        if (designUploadReq.getArtistId() != null) {
            logger.info("ArtistId provided: {}", designUploadReq.getArtistId());
            ArtistInfo artist = artistRepository.findById(UUID.fromString(designUploadReq.getArtistId()))
                    .orElse(null);
            designInfo.setArtist(artist);
            if (artist != null) {
                logger.info("Artist found and set: {}", artist.getName());
            } else {
                logger.warn("Artist not found for id: {}", designUploadReq.getArtistId());
            }
        } else {
            logger.info("No ArtistId provided in request.");
        }

        DesignInfo retDesign = designRepository.save(designInfo);
        logger.info("DesignInfo saved with ID: {}", retDesign.getId());

        List<String> imagePaths = new ArrayList<>();
        if (designUploadReq.getImages() != null && !designUploadReq.getImages().isEmpty()) {
            logger.info("Starting image upload for {} images.", designUploadReq.getImages().size());
            for (MultipartFile file : designUploadReq.getImages()) {
                if (!file.isEmpty()) {
                    String imagePath = null;
                    try {
                        imagePath = imgStorageService.uploadImage(file, designUploadReq.getArtistId(),
                                retDesign.getId().toString(),
                                file.getOriginalFilename());
                        logger.info("Uploaded image: {}, saved to path: {}", file.getOriginalFilename(), imagePath);
                    } catch (IOException e) {
                        logger.error("Error uploading image: {}", file.getOriginalFilename(), e);
                        throw new RuntimeException(e);
                    }
                    imagePaths.add(imagePath);
                } else {
                    logger.warn("Skipping empty file.");
                }
            }
        } else {
            logger.info("No images provided to upload.");
        }
        retDesign.setImagePaths(imagePaths);

        logger.info("Returning saved DesignInfo with ID: {}", retDesign.getId());
        return designRepository.save(retDesign);
    }

    public DesignUploadReqWithoutImgRes uploadDesignWithoutImages(DesignUploadWithoutImgReq designUploadWithoutImgReq, boolean isCustom){ DesignInfo designInfo = new DesignInfo();

        designInfo.setDesignName(designUploadWithoutImgReq.getDesignName());
        designInfo.setDesignStory(designUploadWithoutImgReq.getDesignStory());
        designInfo.setDesignDescription(designUploadWithoutImgReq.getDesignDescription());
        designInfo.setPrice(designUploadWithoutImgReq.getPrice());
        designInfo.setWeight(designUploadWithoutImgReq.getWeight());
        designInfo.setCarats(designUploadWithoutImgReq.getCarats());
        designInfo.setDesignCategory(designInfo.getDesignCategory());
        designInfo.setCustom(isCustom);
        //set it in te



        // Set artist if artistId is provided
        if (designUploadWithoutImgReq.getArtistId() != null) {
            ArtistInfo artist = artistRepository.findById(UUID.fromString(designUploadWithoutImgReq.getArtistId()))
                    .orElse(null);
            designInfo.setArtist(artist);
        }
        DesignInfo retDesign = designRepository.save(designInfo);
        //map retDesign
        DesignUploadReqWithoutImgRes designUploadReqWithoutImgRes = new DesignUploadReqWithoutImgRes();
        designUploadReqWithoutImgRes.setDesignId(retDesign.getId().toString());
        designUploadReqWithoutImgRes.setDesignName(retDesign.getDesignName());
        if ((retDesign.getArtist() != null)) {
            designUploadReqWithoutImgRes.setArtistId(retDesign.getArtist().getId().toString());
        }
        return designUploadReqWithoutImgRes;
    }

    public DesignUploadReqWithoutImgRes uploadDesignImages(DesignImgUploadReq designImgUploadReq){

        DesignInfo retDesign = designRepository.getReferenceById(UUID.fromString(designImgUploadReq.getDesignId()));

        // Handle image uploads if any
        List<String> imagePaths = new ArrayList<>();
        if (designImgUploadReq.getImages() != null && !designImgUploadReq.getImages().isEmpty()) {
            for (MultipartFile file : designImgUploadReq.getImages()) {
                if (!file.isEmpty()) {
                    // Save file to storage (implement your file storage logic)
                    String imagePath = null;
                    try {
                        imagePath = imgStorageService.uploadImage(file, designImgUploadReq.getArtistId(), retDesign.getId().toString() , file.getOriginalFilename());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    imagePaths.add(imagePath);
                }
            }
        }
        retDesign = designRepository.save(retDesign);
        retDesign.setImagePaths(imagePaths);
        DesignUploadReqWithoutImgRes designUploadReqWithoutImgRes = new DesignUploadReqWithoutImgRes();
        designUploadReqWithoutImgRes.setDesignId(retDesign.getId().toString());
        designUploadReqWithoutImgRes.setDesignName(retDesign.getDesignName());
        if ((retDesign.getArtist() != null)) {
            designUploadReqWithoutImgRes.setArtistId(retDesign.getArtist().getId().toString());
        }
        // Save the design
        return designUploadReqWithoutImgRes;
    }

    public DesignInfo updateDesign(DesignUpdateReq designUpdateReq, boolean isCustom){
        DesignInfo designInfo = designRepository.getReferenceById(UUID.fromString(designUpdateReq.getDesignId()));
        designInfo.setDesignName(designUpdateReq.getDesignName());
        designInfo.setDesignStory(designUpdateReq.getDesignStory());
        designInfo.setDesignDescription(designUpdateReq.getDesignDescription());
        designInfo.setPrice(designUpdateReq.getPrice());
        designInfo.setWeight(designUpdateReq.getWeight());
        designInfo.setCarats(designUpdateReq.getCarats());
        designInfo.setDesignCategory(designUpdateReq.getDesignCategory());
        designInfo.setCustom(isCustom);
        //set it in te



        // Set artist if artistId is provided
        if (designUpdateReq.getArtistId() != null) {
            ArtistInfo artist = artistRepository.findById(UUID.fromString(designUpdateReq.getArtistId()))
                    .orElse(null);
            designInfo.setArtist(artist);
        }
        DesignInfo retDesign = designRepository.save(designInfo);

        // Handle image uploads if any
        List<String> imagePaths = new ArrayList<>();
        if (designUpdateReq.getImages() != null && !designUpdateReq.getImages().isEmpty()) {
            for (MultipartFile file : designUpdateReq.getImages()) {
                if (!file.isEmpty()) {
                    // Save file to storage (implement your file storage logic)
                    String imagePath = null;
                    try {
                        imagePath = imgStorageService.uploadImage(file, designUpdateReq.getArtistId(), retDesign.getId().toString() , file.getOriginalFilename());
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




    public ResponseEntity<?> uplpoadImages(String designId, List<MultipartFile> images) {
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

                String fileName = imgStorageService.uploadImage(image ,design.getArtist().getId().toString(), designId , image.getOriginalFilename());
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
    public ResponseEntity<?> getDesignWithImages(String designId){
        try {
            // Get design information in the desired response format
            DesignInfo design = getDesignById(designId);

            DesignInfoDTO designInfoDTO = new DesignInfoDTO();
            designInfoDTO.setDesignId(design.getId());
            designInfoDTO.setDesignName(design.getDesignName());
            designInfoDTO.setDesignStory(design.getDesignStory());
            designInfoDTO.setDesignDescription(design.getDesignDescription());
            designInfoDTO.setDesignCategory(design.getDesignCategory());
            designInfoDTO.setPrice(design.getPrice());
            designInfoDTO.setWeight(design.getWeight());
            designInfoDTO.setCarats(design.getCarats());
            designInfoDTO.setCustom(design.isCustom());
            designInfoDTO.setImageUrls(design.getImagePaths());
            if(design.getArtist() != null) {
                designInfoDTO.setArtist(artistService.getArtistInfoById(design.getArtist().getId()));
            } else {
                designInfoDTO.setArtist(null);
            }
            if(!design.getImagePaths().isEmpty()) designInfoDTO.setPrimaryImageUrl(design.getImagePaths().getFirst());

            designInfoDTO.setCaratsDisplay(design.getCarats() + " ct");
            designInfoDTO.setWeightDisplay(design.getWeight() + " g");
            designInfoDTO.setDesignType((design.isCustom())? DesignConstant.DESING_CUSTOM : DesignConstant.DESING_STANDARD);
            // Return successful response with design data
            designInfoDTO.setFormattedPrice("₹ " + design.getPrice().toString());
            return ResponseEntity.ok(designInfoDTO);

        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Resource not found: " + e.getMessage());
        } catch (Exception e) {
            // Handle any other exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving design: " + e.getMessage());
        }
    }

    public ResponseEntity<?> deleteDesignById(String designId) {
        try {
            DesignInfo design = findById(designId);
            designRepository.delete(design);
            return ResponseEntity.ok("Design deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting design: " + e.getMessage());
        }
    }


}
