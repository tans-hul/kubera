package com.example.Kubera.controllers;

import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.services.CommanService.FileStorageService;
import com.example.Kubera.services.DesignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/design")
public class DesignController {
    @Autowired
    DesignService designService;
    @Autowired
    private FileStorageService fileStorageService;
    @GetMapping("/")
    public ResponseEntity<?> getDesigns(){
        return designService.getList();
    }




    @PostMapping("/{designId}/images")
    public ResponseEntity<?> uploadImages(
            @PathVariable Long designId,
            @RequestParam("images") List<MultipartFile> images) {

        return designService.uplpoadImages(designId,images);
    }

    @GetMapping("/{designId}/images/{fileName}")
    public ResponseEntity<?> getImage(
            @PathVariable Long designId,
            @PathVariable String fileName) {

        return designService.getImage(designId,fileName);

    }

    @GetMapping("/{designId}")
    public ResponseEntity<?> getDesignWithImages(@PathVariable Long designId) {
        return designService.getDesignWithImages(designId);
    }

}
