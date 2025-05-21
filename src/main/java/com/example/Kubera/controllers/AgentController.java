package com.example.Kubera.controllers;


import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.dto.requests.AgentJewellerOrderReq;
import com.example.Kubera.dto.requests.CreateCallFromAgentToJewellerReq;
import com.example.Kubera.dto.requests.GetArtistByAgentReq;
import com.example.Kubera.dto.requests.UpdateProductInfoRequest;
import com.example.Kubera.repositories.AgentRepository;
import com.example.Kubera.services.AgentService;
import com.example.Kubera.services.CommanService.TwilioService;
import com.example.Kubera.services.JewellerService;
import com.example.Kubera.services.ProductInfoService;
import org.checkerframework.checker.units.qual.A;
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
    @PostMapping("/create-order")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> createOrderByAgentJeweller(
            @RequestBody AgentJewellerOrderReq orderRequest) {

        // Get current authenticated agent
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        AgentInfo currentAgent = agentService.findByUsername(username);
        return agentService.createOrderByAgentJeweller(currentAgent.getId().toString(), orderRequest);
    }
}
