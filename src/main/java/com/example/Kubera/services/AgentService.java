package com.example.Kubera.services;

import com.example.Kubera.Entity.*;
import com.example.Kubera.dto.requests.UpdateProductInfoRequest;
import com.example.Kubera.repositories.AgentRepository;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.OrderRepository;
import com.example.Kubera.repositories.ProductInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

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



    public ResponseEntity<?> getOrderByAgentId(Long agentId){

        try {
            // Validate AgentInfo existence
            AgentInfo agent = agentRepository.findById(agentId).orElseThrow(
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

    public ProductInfo getUpdatedProductInfoFromUpdateProdReq(UpdateProductInfoRequest updateProductInfoRequest){
        ProductInfo productInfo = productInfoRepository.findById(updateProductInfoRequest.getProductId()).orElseThrow(
                () -> new RuntimeException("Product with ID " + updateProductInfoRequest.getProductId() + " does not exist.")
        );
        productInfo.setOrderDescription(updateProductInfoRequest.getOrderDescription());
        productInfo.setContractDesign(updateProductInfoRequest.isContractDesign());
        productInfo.setJewellerGold(updateProductInfoRequest.isJewellerGold());
        productInfo.setExistingDesign(updateProductInfoRequest.isExistingDesign());
        productInfo.setPaid(updateProductInfoRequest.isPaid());
        productInfo.setTokenPaid(updateProductInfoRequest.isTokenPaid());
        productInfo.setOrderStatus(updateProductInfoRequest.getOrderStatus());
        return productInfo;
    }

    public ResponseEntity<?> getArtistByAgentId(Long AgentId){

        return new ResponseEntity<>(artistRepository.findByAgentInfo(AgentId),HttpStatusCode.valueOf(200));

    }

    public AgentInfo getAgentById(Long agentId){
        return artistRepository.findById(agentId)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agent not found"))
                .getAgent();
    }

}
