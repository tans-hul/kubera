package com.example.Kubera.services;

import com.example.Kubera.Entity.*;
import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.constants.enums.OrderStatus;
import com.example.Kubera.constants.enums.PaymentStatus;
import com.example.Kubera.custumExceptions.ProductNotFoundException;
import com.example.Kubera.dto.ArtistInfoDTO;
import com.example.Kubera.dto.requests.*;
import com.example.Kubera.dto.responses.ArtistInfoListResponseDTO;
import com.example.Kubera.repositories.*;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AgentService {

    private static Logger logger = LoggerFactory.getLogger(AgentService.class);

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private JewellerService jewellerService;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private DesignService designService;

    @Autowired
    private PaymentRepository paymentRepository;

    public ResponseEntity<?> getOrderByAgentId(String agentId){

        try {
            // Validate AgentInfo existence
            AgentInfo agent = agentRepository.findById(UUID.fromString(agentId)).orElseThrow(
                    () -> new RuntimeException("Agent with ID " + agentId + " does not exist.")
            );

            // Initialize the OrdersSet
            Set<OrderTable> ordersSet = new java.util.HashSet<>();

            // Process all artists associated with the agent
            List<ArtistInfo> artistSet = agent.getArtists();
            if (artistSet != null) {
                artistSet.forEach(artist -> {
                    ordersSet.addAll(orderRepository.findOrdersByArtistId(artist.getId()));
                });
            }

            // Process all jewellers associated with the agent
            List<JewellersInfo> jewellersSet = agent.getJewellers();
            if (jewellersSet != null) {
                jewellersSet.forEach(jeweller -> {
                    ordersSet.addAll(orderRepository.findOrderByJewellerId(jeweller.getId()));
                });
            }

            // Return the response with orders
            return new ResponseEntity<>(ordersSet, null, HttpStatusCode.valueOf(200));

        } catch (RuntimeException ex) {
            // Handle known exceptions (e.g., missing agent)
            return new ResponseEntity<>(ex.getMessage(), null, HttpStatusCode.valueOf(404));
        } catch (Exception ex) {
            // Handle unexpected exceptions
            return new ResponseEntity<>("An unexpected error occurred: " + ex.getMessage(), null, HttpStatusCode.valueOf(500));
        }
    }

    public AgentInfo findByUsername(String username) {
        return agentRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Agent not found with username: " + username
                ));
    }


    public ProductInfo getUpdatedProductInfoFromUpdateProdReq(UpdateProductInfoRequest updateProductInfoRequest){
        ProductInfo productInfo = productInfoRepository.findById(UUID.fromString(updateProductInfoRequest.getProductId())).orElseThrow(
                () -> new RuntimeException("Product with ID " + updateProductInfoRequest.getProductId() + " does not exist.")
        );
        productInfo.setOrderDescription(updateProductInfoRequest.getOrderDescription());
        productInfo.setContractDesign(updateProductInfoRequest.isContractDesign());
        productInfo.setJewellerGold(updateProductInfoRequest.isJewellerGold());
        productInfo.setExistingDesign(updateProductInfoRequest.isExistingDesign());
        productInfo.setPaid(updateProductInfoRequest.isPaid());
        productInfo.setTokenPaid(updateProductInfoRequest.isTokenPaid());
        productInfo.setOrderStatus(updateProductInfoRequest.getOrderStatus());
        productInfoRepository.save(productInfo);
        return productInfo;
    }

    public List<ArtistInfoListResponseDTO> getArtistByAgentId(AgentInfo agent) {
        logger.info("Fetching artists for Agent ID: {}", agent.getName());
        return agent.getArtists().stream()
                .map(artist -> {
                    ArtistInfoListResponseDTO response = new ArtistInfoListResponseDTO();
                    ArtistInfoDTO artistInfoDTO = new ArtistInfoDTO();
                    artistInfoDTO.setArtistId(artist.getId());
                    artistInfoDTO.setArtistName(artist.getName());
                    artistInfoDTO.setEmail(artist.getEmail());
                    artistInfoDTO.setPhone(artist.getPhoneNumber());
                    response.setArtistInfoDTO(artistInfoDTO);

                    return response;
                })
                .collect(Collectors.toList());
    }

    public AgentInfo getAgentById(String agentId){
        logger.info("Inside getAgentById with Agent Id : {}",agentId);
        return agentRepository.findById(UUID.fromString(agentId))
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found"));
    }

    public ResponseEntity<?> createOrderByAgentJeweller(String agentId, AgentJewellerOrderReq orderRequest) {
        try {
            // Validate agent, jeweller and artist
            AgentInfo agent = agentRepository.findById(UUID.fromString(agentId))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found"));

            JewellersInfo jeweller = jewellerService.getJewellerById(orderRequest.getJewellerId());
            ArtistInfo artist = artistRepository.findById(UUID.fromString(orderRequest.getArtistId()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artist not found"));

            // Create and save the order
            OrderTable order = new OrderTable();
            order.setJeweller(jeweller);
            order.setArtist(artist);
            order.setOrderDate(LocalDate.now());
            order.setOrderStatus(OrderStatus.PENDING);
            order.setPaid(false);
            order.setTokenPaid(false);
            order.setIsFulfilled(OrderConstants.ORDER_PLACED);

            // Process each design request
            List<ProductInfo> productDetails = new ArrayList<>();
            BigDecimal totalOrderAmount = BigDecimal.ZERO;

            for (DesignUploadReqForCustomOrder designReq : orderRequest.getDesignUploadReqForCustomOrder()) {
                // Upload custom design
                DesignUploadReq designUploadReq = designReq.getDesignUploadReq();
                designUploadReq.setArtistId(orderRequest.getArtistId());
                designReq.setDesignUploadReq(designUploadReq);
                DesignInfo design = designService.uploadDesign(designReq.getDesignUploadReq(), true);

                // Calculate amounts
                BigDecimal designTotal = design.getPrice().multiply(BigDecimal.valueOf(designReq.getQuantity()));
                BigDecimal tax = designTotal.multiply(BigDecimal.valueOf(0.03));
                BigDecimal serviceCharges = designTotal.multiply(BigDecimal.valueOf(0.01));
                BigDecimal totalAmount = designTotal.add(tax).add(serviceCharges);
                totalOrderAmount = totalOrderAmount.add(totalAmount);

                // Create payment
                PaymentsTable payment = new PaymentsTable();
                payment.setTotalAmount(totalAmount);
                payment.setTax(tax);
                payment.setServiceCharges(serviceCharges);
                payment.setPaymentStatus(PaymentStatus.PENDING);
                payment = paymentRepository.save(payment);

                // Create product info
                ProductInfo product = new ProductInfo();
                product.setDesign(design);
                product.setPayment(payment);
                product.setOrder(order);
                product.setJewellerGold(designReq.isJewellerGold());
                product.setContractDesign(designReq.isNewContract());
                product.setExistingDesign(designReq.isExisting());
                product.setOrderDescription(designReq.getOrderDescription());
                product.setOrderStatus(OrderStatus.PENDING.name());
                product.setPaid(false);
                product.setTokenPaid(false);
                product.setFulfilledSingle(false);

                productDetails.add(product);
            }

            order.setProducts(productDetails);
            order = orderRepository.save(order);

            return new ResponseEntity<>(order, HttpStatus.CREATED);

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating order: " + e.getMessage());
        }
    }

}
