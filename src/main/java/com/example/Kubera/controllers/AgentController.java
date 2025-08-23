package com.example.Kubera.controllers;


import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.dto.requests.*;
import com.example.Kubera.dto.responses.ArtistInfoListResponseDTO;
import com.example.Kubera.dto.responses.JewellerInfoResponseDTO;
import com.example.Kubera.services.AgentService;
import com.example.Kubera.services.CommanService.TwilioService;
import com.example.Kubera.services.JewellerService;
import com.example.Kubera.services.ProductInfoService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/agent")
@CrossOrigin(origins = "*")
public class AgentController {

    private static Logger logger = LoggerFactory.getLogger(AgentController.class);

    @Autowired
    private AgentService agentService;

    @Autowired
    private ProductInfoService productInfoService;

    @Autowired
    TwilioService twilioService;

    @Autowired
    JewellerService jewellerService;

    @PutMapping("/updateproduct" )
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> updateProductInfo(@RequestBody UpdateProductInfoRequest updatedProductInfo){
        //sets updated Field
        ProductInfo updatedProdInfo = agentService.getUpdatedProductInfoFromUpdateProdReq(updatedProductInfo);
        assert updatedProdInfo != null;
        //returns the whole Updated Product
        return productInfoService.editProduct(updatedProdInfo);

    }
    @GetMapping("/getArtistForAgent")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> getArtistyAgent() {
        logger.info("Starting getArtistForAgent request");
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            logger.info("Processing request for agent username: {}", username);

            AgentInfo agent = agentService.findByUsername(username);
            logger.debug("Found agent with ID: {}", agent.getId());

            List<ArtistInfoListResponseDTO> artistResponse = agentService.getArtistByAgentId(agent);
            logger.info("Successfully retrieved {} artists for agent", artistResponse.size());

            return ResponseEntity.ok(artistResponse);

        } catch (ResponseStatusException ex) {
            logger.error("ResponseStatusException in getArtistForAgent: status={}, reason={}",
                    ex.getStatusCode(), ex.getReason());
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());

        } catch (Exception ex) {
            logger.error("Unexpected error in getArtistForAgent", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + ex.getMessage());
        }
    }

    @GetMapping("/getAllJewellers")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> getAllJewellers() {
        try {
            // Fetch all jewellers from the database
            List<JewellersInfo> jewellers = jewellerService.getAllJewellers();

            if (jewellers.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }

            // Map the jewellers to a simplified response DTO
            List<JewellerInfoResponseDTO> response = jewellers.stream()
                    .map(jeweller -> {
                        JewellerInfoResponseDTO dto = new JewellerInfoResponseDTO();
                        dto.setId(jeweller.getId().toString());
                        dto.setName(jeweller.getName());
                        dto.setEmail(jeweller.getEmail());
                        dto.setPhoneNumber(jeweller.getPhoneNumber());
                        return dto;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }



    @GetMapping("/call")
        public ResponseEntity<?> call(@RequestBody CreateCallFromAgentToJewellerReq createCallFromAgentToJewellerReq){
        AgentInfo agentInfo = agentService.getAgentById(createCallFromAgentToJewellerReq.getAgenntId());
        JewellersInfo jewellersInfo = jewellerService.getJewellerById(createCallFromAgentToJewellerReq.getJewellerId());
        logger.info("Found agent: {}", agentInfo.getName());
        assert jewellersInfo != null;
        assert agentInfo != null;
        twilioService.callFromAgentToJeweler(agentInfo.getUsername(), jewellersInfo.getUsername());
        return ResponseEntity.ok("Call placed successfully");
    }
//    @PostMapping("/create-order" )
//    @PreAuthorize("hasRole('AGENT')")
//    @CrossOrigin(origins = "*")
//    public ResponseEntity<?> createOrderByAgentJeweller(
//            @RequestBody AgentJewellerOrderReq orderRequest) {
//
//        // Get current authenticated agent
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        AgentInfo currentAgent = agentService.findByUsername(username);
//        return agentService.createOrderByAgentJeweller(currentAgent.getId().toString(), orderRequest);
//    }

    @PostMapping(value = "/create-order", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('AGENT')")
    @CrossOrigin(origins = "*")
    public ResponseEntity<?> createOrderByAgentJeweller(
            @ModelAttribute AgentJewellerOrderReq orderRequest) {

        try {
            // Get current authenticated agent
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            AgentInfo currentAgent = agentService.findByUsername(username);

            // Pass the request to the service layer
            return agentService.createOrderByAgentJeweller(currentAgent.getId().toString(), orderRequest);
        } catch (Exception e) {
            logger.error("Error creating order: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while creating the order: " + e.getMessage());
        }
    }
}
