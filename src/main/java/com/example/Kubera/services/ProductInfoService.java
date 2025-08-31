package com.example.Kubera.services;

import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.custumExceptions.ProductNotFoundException;
import com.example.Kubera.dto.ProductDetailsDTO;
import com.example.Kubera.repositories.OrderRepository;
import com.example.Kubera.repositories.ProductInfoRepository;
import com.example.Kubera.services.CommanService.PaymentServices;
import com.example.Kubera.services.CommanService.Utilities;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductInfoService {

    private static Logger logger = LoggerFactory.getLogger(ProductInfoService.class);


    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AgentService agentService;

    @Autowired
    private PaymentServices paymentServices;

    @Autowired
    private DesignService designService;

    @Autowired
    private Utilities utils;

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
    private ProductDetailsDTO buildProductDetails(ProductInfo product) {
        return ProductDetailsDTO.builder()
                .productId(product.getId())
                .orderDescription(product.getOrderDescription())
                .design(designService.buildDesignInfoDTO(product.getDesign()))
                .isContractDesign(product.isContractDesign())
                .isJewellerGold(product.isJewellerGold())
                .isExistingDesign(product.isExistingDesign())
                .isPaid(product.isPaid())
                .isTokenPaid(product.isTokenPaid())
                .orderStatus(product.getOrderStatus())
                .isFulfilledSingle(product.isFulfilledSingle())
                .payment(paymentServices.buildPaymentDetails(product.getPayment()))
//                .productDisplayName(product.getDesign().getDesignName())
//                .category(product.getDesign() != null ? product.getDesign().getDesignCategory() : null)
//                .basePrice(product.getDesign() != null ? product.getDesign().getPrice() : null)
//                .finalPrice(calculateFinalProductPrice(product))
                .weight(utils.formatWeightInfo(product.getDesign().getWeight()))
//                .caratsIn(utils.formatCaratsInfo(product.getDesign().getCarats()))
                .isContractDesign(product.getDesign() != null ? product.getDesign().isCustom() : false)
//                .primaryImageUrl(getPrimaryImageUrl(product.getDesign()))
//                .primaryImageUrl(product.getDesign().getImagePaths().getFirst()) //TODO

                .build();
    }
    public List<ProductDetailsDTO> buildProductsList(List<ProductInfo> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }

        return products.stream()
                .map(this::buildProductDetails)
                .collect(Collectors.toList());
    }
    /**
     * Fetches product by ID with proper error handling
     */
    private ProductInfo fetchProductById(UUID productId) {
        logger.debug("Fetching product with ID: {}", productId);

        return productInfoRepository.findById(productId)
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {}", productId);
                    return new ProductNotFoundException("Product with ID " + productId + " does not exist");
                });
    }




}
