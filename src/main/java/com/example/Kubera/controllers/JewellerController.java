package com.example.Kubera.controllers;

import com.example.Kubera.dto.requests.JewellerOrderReq;
import com.example.Kubera.services.JewellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jeweller")
public class JewellerController {


    @Autowired
    private JewellerService jewellerService;

    @PostMapping("/order")
    public ResponseEntity<?> placeOrder(JewellerOrderReq jewellerOrderReq){
        return jewellerService.placeOrder(jewellerOrderReq);
    }


}
