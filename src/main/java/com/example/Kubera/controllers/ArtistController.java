package com.example.Kubera.controllers;

import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.dto.requests.UpdateProductByArtistReq;
import com.example.Kubera.services.ArtistService;
import com.example.Kubera.services.ProductInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artist")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @Autowired
    private ProductInfoService productInfoService;

    @PutMapping("/updateproduct")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<?> updateProductInfo(@RequestBody UpdateProductByArtistReq updateProductByArtistReq){
        ProductInfo updatedProductInfo = artistService.getUpdatedProductInfoFromUpdateProdReq(updateProductByArtistReq);
        assert updatedProductInfo != null;

        return productInfoService.editProduct(updatedProductInfo);
    }
}
