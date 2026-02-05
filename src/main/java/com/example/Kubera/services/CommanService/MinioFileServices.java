package com.example.Kubera.services.CommanService;

import com.example.Kubera.services.interfaces.CloudBucketStorage;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.MinioException;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MinioFileServices implements CloudBucketStorage {
    private static final Logger logger = LoggerFactory.getLogger(MinioFileServices.class);
    @Autowired
    private final MinioClient minioClient;

    @Value("${minio.bucketName}")
    private String bucketName;

    @Value("${minio.baseUrl}")
    private String minioBaseUrl;
    public MinioFileServices(MinioClient minioClient){
        this.minioClient= minioClient;
    }


    public String uploadImage(MultipartFile file, String artistId, String designId, String filename) throws IOException {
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
        String fullPath = CloudBucketStorage.folderPathGen(artistId, designId, originalFilename);
        logger.debug("Generated storage path: {}", fullPath);

        try {
            // Upload object using the generated fullPath as the object key
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fullPath) // use full path as object key
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // Verify the object was stored by retrieving its metadata
            try {
                StatObjectResponse stat = minioClient.statObject(
                        StatObjectArgs.builder().bucket(bucketName).object(fullPath).build()
                );
                logger.debug("Stat for uploaded object {}: size={}, etag={}", fullPath, stat.size(), stat.etag());
            } catch (Exception e) {
                logger.error("Uploaded object not found after putObject for key {}: {}", fullPath, e.getMessage(), e);
                throw new IOException("Uploaded object not found after upload for key: " + fullPath, e);
            }

            // Generate presigned URL for access (expiry in seconds)
            String presignedUrl = minioClient.getPresignedObjectUrl(
                    io.minio.GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(fullPath)
                            .method(io.minio.http.Method.GET)
                            .expiry(24 * 60 * 60) // seconds
                            .build()
            );

            String publicUrl = minioBaseUrl + "/" + bucketName + "/" + URLEncoder.encode(fullPath, StandardCharsets.UTF_8);

            logger.info("Successfully uploaded image to {} (presignedUrl returned)", fullPath);
            // Prefer returning the presigned URL so callers can directly access the file; store `fullPath` in DB for later reference
            return presignedUrl != null ? presignedUrl : publicUrl;
        } catch (MinioException e) {
            logger.error("MinIO Cloud Storage error during upload: {}", e.getMessage(), e);
            throw new IOException("Failed to upload file to MinIO Cloud Storage: " + e.getMessage(), e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeyException | IOException e) {
            throw new RuntimeException(e);
        }
    }

}
