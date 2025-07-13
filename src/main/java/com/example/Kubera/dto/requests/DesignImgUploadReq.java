package com.example.Kubera.dto.requests;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@Data
public class DesignImgUploadReq {
    @JsonIgnore // Add this to prevent serialization issues
    private transient List<MultipartFile> images;
    private String artistId;
    private String designId;
}
