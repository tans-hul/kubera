package com.example.Kubera.controllers;

import com.example.Kubera.Entity.*;
import com.example.Kubera.dto.requests.GetJewellerOrderOrWalletReq;
import com.example.Kubera.dto.requests.JewellerOrderReq;
import com.example.Kubera.dto.responses.GetOrderListByJewellerRes;
import com.example.Kubera.dto.responses.OrderDetailsResponseDTO;
import com.example.Kubera.services.AgentService;
import com.example.Kubera.services.ArtistService;
import com.example.Kubera.services.JewellerService;
import com.example.Kubera.services.OrderService;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jeweller")
@CrossOrigin(origins = "*")
public class JewellerController {

    private static final Logger logger = LoggerFactory.getLogger(JewellerController.class);
    @Autowired
    private JewellerService jewellerService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private AgentService agentService;

    @Autowired
    private ArtistService artistService;

    @PostMapping("/order")
    public ResponseEntity<?> placeOrder(JewellerOrderReq jewellerOrderReq){
        return jewellerService.placeOrder(jewellerOrderReq);
    }

    @PostMapping("/get-orders")
    @PreAuthorize("hasRole('JEWELLER') or hasRole('AGENT')")
    public ResponseEntity<?> getOrders(@RequestBody(required = false) GetJewellerOrderOrWalletReq request) {
        logger.info("Starting getOrders request");

        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String loggedInUsername = principal instanceof UserDetails ?
                    ((UserDetails) principal).getUsername() :
                    principal.toString();

            logger.info("Processing request for user: {}", loggedInUsername);

            Collection<? extends GrantedAuthority> authorities =
                    SecurityContextHolder.getContext().getAuthentication().getAuthorities();
            boolean isAgent = authorities.stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));
            boolean isJeweller = authorities.stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_JEWELLER"));
            boolean isArtist = authorities.stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ARTIST"));

            logger.info("User role determined - isAgent: {}", isAgent);



            String jewellerId;
            List<?> orders;
            if (isAgent) {
                logger.info("Processing request for agent user");

                jewellerId = request.getJewellerId();
                AgentInfo agent = agentService.findByUsername(loggedInUsername);
                if (agent == null) {
                    logger.error("No agent found for username: {}", loggedInUsername);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("Agent not found");
                }

                // Get orders
                 orders = orderService.getAllOrdersUnderAgent(agent);
                if (orders.isEmpty()) {
                    logger.info("No orders found for agent: {}", agent.getId());
                    return ResponseEntity.ok(Collections.emptyList());
                }

                logger.info("Successfully retrieved {} orders for agent: {}",
                        orders.size(), agent.getId());
                return ResponseEntity.ok(orders);
            }
            if(isJeweller) {
                logger.info("Processing request for jeweller user");
                // For jeweller, get ID from their token/username
                JewellersInfo jeweller = jewellerService.findByUsername(loggedInUsername);
                jewellerId = jeweller.getId().toString();
                logger.info("Fetching orders for jewellerId: {}", jewellerId);
                orders = jewellerService.getAllOrders(jewellerId);
                if (orders.isEmpty()) {
                    logger.info("No orders found for jewellerId: {}", jewellerId);
                    return ResponseEntity
                            .status(HttpStatus.NO_CONTENT)
                            .build();
                }
                logger.info("Successfully retrieved {} orders for jewellerId: {}", orders.size(), jewellerId);
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(orders);

            }
            if(isArtist) {
                ArtistInfo artistInfo = artistService.findByUsername(loggedInUsername);
                logger.info("Processing request for artist user: {}", artistInfo.getId());
                // convert Orders to List<OrderDetailsResponseDTO>
                List<OrderTable> rawOrders = orderService.getOrdersByArtist(artistInfo);
                orders = rawOrders.stream()
                        .map(o -> OrderDetailsResponseDTO.builder()
                                .orderId(o.getId())
                                .orderNumber(o.getId() != null ? o.getId().toString() : null)
                                .orderDate(o.getOrderDate())
                                .orderStatus(o.getOrderStatus())
                                .orderStatusDisplay(o.getOrderStatus() != null ? o.getOrderStatus().name() : null)
                                .isPaid(o.isPaid())
                                .isTokenPaid(o.isTokenPaid())
                                .isFulfilled(o.getIsFulfilled() != null &&
                                        (o.getIsFulfilled().equalsIgnoreCase("true")
                                                || o.getIsFulfilled().equalsIgnoreCase("yes")
                                                || o.getIsFulfilled().equalsIgnoreCase("y")
                                                || o.getIsFulfilled().equals("1")))
                                // fill nested DTOs as required; using nulls for now
                                .jeweller(null)
                                .artist(null)
                                .products(null)
                                .payments(null)
                                .paymentSummary(null)
                                .tracking(null)
                                .orderUpdates(null)
                                .estimatedDeliveryDate(null)
                                .deliveryAddress(null)
                                .orderTotals(null)
                                .build())
                        .collect(java.util.stream.Collectors.toList());

                if (orders.isEmpty()) {
                    logger.info("No orders found for jewellerId: {}", artistInfo.getId());
                    return ResponseEntity
                            .status(HttpStatus.NO_CONTENT)
                            .build();
                }
                logger.info("Successfully retrieved {} orders for jewellerId: {}", orders.size(), artistInfo.getId());
                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(orders);

            }







        } catch (ResponseStatusException e) {
            logger.warn("ResponseStatusException occurred: {} - {}", e.getStatusCode(), e.getReason());
            return ResponseEntity
                    .status(e.getStatusCode())
                    .body(e.getReason());
        } catch (Exception e) {
            logger.error("Unexpected error occurred in getOrders", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred");
        }
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An unexpected error occurred");
    }
    @PostMapping("/wallet-balance")
    @PreAuthorize("hasRole('JEWELLER') or hasRole('AGENT')")
    public ResponseEntity<?> getWalletBalance(@RequestBody(required = true) GetJewellerOrderOrWalletReq request) {
        try {
            // Get current user details
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String loggedInUsername = principal instanceof UserDetails ?
                    ((UserDetails) principal).getUsername() :
                    principal.toString();

            // Check if user is an agent
            boolean isAgent = SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));

            // Validate request
            if (request.getJewellerId() == null) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Jeweller ID is required");
            }

            // If user is a jeweller, verify they're requesting their own wallet
            if (!isAgent) {
                JewellersInfo jeweller = jewellerService.findByUsername(loggedInUsername);
                if (!jeweller.getId().equals(request.getJewellerId())) {
                    return ResponseEntity
                            .status(HttpStatus.FORBIDDEN)
                            .body("You can only view your own wallet balance");
                }
            }

            // Get wallet balance
            JewellersInfo jeweller = jewellerService.getJewellerById(request.getJewellerId());
            JewellerWallet wallet = jeweller.getWallet();

            if (wallet == null) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Wallet not found for jeweller");
            }

            return ResponseEntity.ok()
                    .body(Map.of(
                            "jewellerId", jeweller.getId(),
                            "balance", wallet.getBalance()
                    ));

        } catch (ResponseStatusException e) {
            return ResponseEntity
                    .status(e.getStatusCode())
                    .body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred");
        }
    }


}
