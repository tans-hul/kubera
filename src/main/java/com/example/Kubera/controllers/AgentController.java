package com.example.Kubera.controllers;


import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.dto.UpdateProductInfoRequest;
import com.example.Kubera.repositories.AgentRepository;
import com.example.Kubera.services.AgentService;
import com.example.Kubera.services.ProductInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @Autowired
    private ProductInfoService productInfoService;

    @PutMapping("/product")
    @PreAuthorize("AGENT")
    public ResponseEntity<?> updateProductInfo(@RequestBody UpdateProductInfoRequest updatedProductInfo){
        //sets updated Field
        ProductInfo updatedProdInfo = agentService.getUpdatedProductInfoFromUpdateProdReq(updatedProductInfo);
        assert updatedProdInfo != null;
        //returns the whole Updated Product
        return productInfoService.editProductByAgent(updatedProdInfo);

    }
}
