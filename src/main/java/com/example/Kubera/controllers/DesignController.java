package com.example.Kubera.controllers;

import com.example.Kubera.services.DesignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/design")
public class DesignController {
    @Autowired
    DesignService designService;
    @GetMapping("/")
    public ResponseEntity<?> getDesigns(){
        return designService.getList();
    }

}
