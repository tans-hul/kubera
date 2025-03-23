package com.example.Kubera.Security;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

@Configuration
public class GoogleCloudConfig {

    @Value("${google.cloud.project-id}")
    private String projectId;

    @Value("${google.cloud.credentials.location:classpath:gcp-credentials.json}")
    private String credentialsLocation;

    @Bean
    public Storage googleCloudStorage() throws IOException {
        GoogleCredentials credentials;

        try {
            // Try to load credentials from file
            credentials = GoogleCredentials.fromStream(
                    new ClassPathResource(credentialsLocation.replace("classpath:", "")).getInputStream());
        } catch (Exception e) {
            // Fallback to default credentials
            credentials = GoogleCredentials.getApplicationDefault();
        }

        return StorageOptions.newBuilder()
                .setProjectId(projectId)
                .setCredentials(credentials)
                .build()
                .getService();
    }
}