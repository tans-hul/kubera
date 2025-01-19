package com.example.Kubera.services;

import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.dto.requests.UpdateProductByArtistReq;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.ProductInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class ArtistService {
    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private ProductInfoRepository productInfoRepository;

    public ProductInfo getUpdatedProductInfoFromUpdateProdReq(UpdateProductByArtistReq updateProductByArtistReq){
        ProductInfo productInfo = productInfoRepository.findById(updateProductByArtistReq.getProductId()).orElseThrow(
                () -> new RuntimeException("Product with ID " + updateProductByArtistReq.getProductId() + " does not exist.")
        );
        if(updateProductByArtistReq.getOrderStatus() != null)productInfo.setOrderStatus(updateProductByArtistReq.getOrderStatus());
        productInfo.setFulfilledSingle(updateProductByArtistReq.isFulfilledSingle());
        return productInfo;
    }


}
