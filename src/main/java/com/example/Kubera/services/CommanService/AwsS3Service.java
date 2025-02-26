//package com.example.Kubera.services.CommanService;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import software.amazon.awssdk.core.sync.RequestBody;
//import software.amazon.awssdk.services.s3.S3Client;
//import software.amazon.awssdk.services.s3.model.PutObjectRequest;
//import software.amazon.awssdk.services.s3.model.GetObjectRequest;
//import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
//import software.amazon.awssdk.services.s3.model.S3Exception;
//
//import java.io.IOException;
//import java.io.InputStream;
//import java.time.Instant;
//import java.util.UUID;
//
//@Service
//public class AwsS3Service {
//
//    @Autowired
//    private S3Client s3Client;
//
//    @Value("${cloud.aws.s3.bucket}")
//    private String bucketName;
//
//    public void uploadFile(String Name, InputStream file) {
//        try {
//            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(generateUniqueFileName(Name))
//                    .build();
//
//            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file, file.available()));
//        } catch (S3Exception | IOException e) {
//            throw new RuntimeException("Error uploading file to S3", e);
//        }
//    }
//
//    public InputStream downloadFile(String key) {
//        try {
//            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(key)
//                    .build();
//
//            return s3Client.getObject(getObjectRequest);
//        } catch (S3Exception e) {
//            throw new RuntimeException("Error downloading file from S3", e);
//        }
//    }
//
//    public void deleteFile(String key) {
//        try {
//            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(key)
//                    .build();
//
//            s3Client.deleteObject(deleteObjectRequest);
//        } catch (S3Exception e) {
//            throw new RuntimeException("Error deleting file from S3", e);
//        }
//    }
//    public String generateUniqueFileName(String originalFileName) {
//        // Get the file extimagesension (if any)
//        // Generate a unique name using timestamp and UUID
//        String timestamp = Instant.now().toString().replace(":", "-"); // Remove colons for S3 compatibility
//        String uniqueName = "file-" + timestamp + "-" + UUID.randomUUID() + originalFileName;
//
//        return uniqueName;
//    }
//
//}