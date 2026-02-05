package com.example.Kubera.services.interfaces;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public interface CloudBucketStorage {
    public String uploadImage(MultipartFile file, String artistId, String designId, String filename) throws IOException;

    public static String folderPathGen(String artistId , String designId , String filename){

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
