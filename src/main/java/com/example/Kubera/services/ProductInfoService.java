package com.example.Kubera.services;

import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.repositories.OrderRepository;
import com.example.Kubera.repositories.ProductInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductInfoService {
    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AgentService agentService;




    public ResponseEntity<?> editProduct(ProductInfo updatedProduct){
        try {
            // Validate that the product exists
            ProductInfo existingProduct = productInfoRepository.findById(updatedProduct.getId())
                    .orElseThrow(() -> new RuntimeException("Product with ID " + updatedProduct.getId() + " does not exist."));

            // Update fields selectively
            if (updatedProduct.getOrderDescription() != null) {
                existingProduct.setOrderDescription(updatedProduct.getOrderDescription());
            }
            existingProduct.setContractDesign(updatedProduct.isContractDesign());
            existingProduct.setJewellerGold(updatedProduct.isJewellerGold());
            existingProduct.setExistingDesign(updatedProduct.isExistingDesign());
            existingProduct.setPaid(updatedProduct.isPaid());
            existingProduct.setTokenPaid(updatedProduct.isTokenPaid());
            if (updatedProduct.getOrderStatus() != null) {
                existingProduct.setOrderStatus(updatedProduct.getOrderStatus());
            }
            existingProduct.setFulfilledSingle(updatedProduct.isFulfilledSingle());

            // Update related entities if provided (Design, Payment, Order, etc.)
            if (updatedProduct.getDesign() != null) {
                existingProduct.setDesign(updatedProduct.getDesign());
            }
            if (updatedProduct.getPayment() != null) {
                existingProduct.setPayment(updatedProduct.getPayment());
            }
            if (updatedProduct.getOrder() != null) {
                existingProduct.setOrder(updatedProduct.getOrder());
            }

            // Save the updated product
            productInfoRepository.save(existingProduct);

            // Return success response
            return ResponseEntity.ok("Product updated successfully.");

        } catch (RuntimeException e) {
            // Handle errors like missing product
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Handle unexpected errors
            return ResponseEntity.internalServerError().body("An unexpected error occurred: " + e.getMessage());
        }
    }



    public ProductInfo getProductById(String productId) {
        return productInfoRepository.findById(UUID.fromString(productId))
                .orElseThrow(() -> new RuntimeException("Product with ID " + productId + " does not exist."));
    }


}
