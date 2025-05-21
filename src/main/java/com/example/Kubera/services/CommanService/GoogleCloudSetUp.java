package com.example.Kubera.services.CommanService;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.StorageException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
public class GoogleCloudSetUp {

    private static final Logger logger = LoggerFactory.getLogger(GoogleCloudSetUp.class);

    @Autowired
    private Storage storage;

    @Value("${google.cloud.bucketName}")
    private String bucketName;


    public GoogleCloudSetUp(Storage storage) {

        this.storage = storage;

    }

    /// uplaod Images get params as multipart file and folder path and at last file name
    /// file path would be something liek artist_id/design_id/

    public String uploadImage(MultipartFile file, String artistId, String designId, String filename) throws IOException {

        try {
            // Check if file is empty
            if (file == null || file.isEmpty()) {
                logger.error("Failed to upload image: File is empty or null");
                throw new IllegalArgumentException("Cannot upload empty file");
            }

            // Validate file content type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                logger.error("Failed to upload image: Invalid content type - {}", contentType);
                throw new IllegalArgumentException("Only image files are allowed");
            }

            // Check artist and design IDs
            if (artistId.isEmpty() || designId.isEmpty()) {
                logger.error("Failed to upload image: Invalid artistId ({}) or designId ({})", artistId, designId);
                throw new IllegalArgumentException("Invalid artist or design ID");
            }

            // Use original filename if none provided
            String originalFilename = StringUtils.hasText(filename) ? filename : file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                logger.error("Failed to upload image: No filename available");
                throw new IllegalArgumentException("Filename cannot be determined");
            }

            logger.info("Starting upload of file {} for artist {} and design {}", originalFilename, artistId, designId);

            // Generate full path using the helper method
            String fullPath = folderPathGen(artistId, designId, originalFilename);
            logger.debug("Generated storage path: {}", fullPath);

            // Prepare GCS blob information
            BlobId blobId = BlobId.of(bucketName, fullPath);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType(file.getContentType())
                    .build();

            // Upload file to Google Cloud Storage
            try {
                storage.create(blobInfo, file.getBytes());
                String publicUrl = "https://storage.googleapis.com/" + bucketName + "/" + fullPath;
                logger.info("Successfully uploaded image to {}", publicUrl);
                return publicUrl;
            } catch (StorageException e) {
                logger.error("Google Cloud Storage error during upload: {}", e.getMessage(), e);
                throw new IOException("Failed to upload file to Google Cloud Storage: " + e.getMessage(), e);
            }
        } catch (Exception e) {
            // logger all exceptions not already caught
            if (!(e instanceof IllegalArgumentException)) {
                logger.error("Unexpected error during image upload: {}", e.getMessage(), e);
            }
            throw e; // Re-throw to allow caller to handle
        }
    }

    public String folderPathGen(String artistId , String designId , String filename){

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String timestamp = now.format(formatter);

        // Extract file extension
        String extension = "";
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            extension = filename.substring(lastDotIndex);
            filename = filename.substring(0, lastDotIndex);
        }

        // Create a path with artistId/designId/filename_timestamp.extension
        String sanitizedFilename = filename.replaceAll("[^a-zA-Z0-9.-]", "_");
        String newFilename = sanitizedFilename + "_" + timestamp + extension;

        // Build the complete path
        String folderPath = artistId + "/" + designId + "/" + newFilename;

        return folderPath;
    }
}
