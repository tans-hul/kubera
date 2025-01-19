package com.example.Kubera.controllers;


import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.dto.requests.GetArtistByAgentReq;
import com.example.Kubera.dto.requests.UpdateProductInfoRequest;
import com.example.Kubera.services.AgentService;
import com.example.Kubera.services.ProductInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @Autowired
    private ProductInfoService productInfoService;

    @PutMapping("/updateproduct")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> updateProductInfo(@RequestBody UpdateProductInfoRequest updatedProductInfo){
        //sets updated Field
        ProductInfo updatedProdInfo = agentService.getUpdatedProductInfoFromUpdateProdReq(updatedProductInfo);
        assert updatedProdInfo != null;
        //returns the whole Updated Product
        return productInfoService.editProduct(updatedProdInfo);

    }
    @PostMapping("/getArtistForAgent")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> getArtistyAgent(@RequestBody GetArtistByAgentReq req){
        return agentService.getArtistByAgentId(req.getArtist_id());
    }
}
