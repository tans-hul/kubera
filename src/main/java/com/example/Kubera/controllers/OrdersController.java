package com.example.Kubera.controllers;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.dto.responses.OrderDetailsResponseDTO;
import com.example.Kubera.services.AgentService;
import com.example.Kubera.services.OrderService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrdersController {
    private static final Logger logger = LoggerFactory.getLogger(OrdersController.class);
    @Autowired
    private OrderService orderService;

    @Autowired
    private AgentService agentService;

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailsResponseDTO> getOrderDetails(@PathVariable String orderId) {
        OrderDetailsResponseDTO orderDetails = orderService.getOrderDetailResponse(orderId);
        return ResponseEntity.ok(orderDetails);
    }
    @GetMapping("/")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<?> orderListByAgent() {
        logger.info("Processing order list request for agent");
        try {
            // Get authentication principal
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal == null) {
                logger.error("No authentication principal found");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User not authenticated");
            }

            // Get username
            String loggedInUsername = principal instanceof UserDetails ?
                    ((UserDetails) principal).getUsername() :
                    principal.toString();

            if (StringUtils.isEmpty(loggedInUsername)) {
                logger.error("Username is empty");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid username");
            }

            // Verify agent role
            boolean isAgent = SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));

            if (!isAgent) {
                logger.error("User {} does not have AGENT role", loggedInUsername);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("User is not authorized as an agent");
            }

            // Get agent info
            AgentInfo agent = agentService.findByUsername(loggedInUsername);
            if (agent == null) {
                logger.error("No agent found for username: {}", loggedInUsername);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Agent not found");
            }

            // Get orders
            List<OrderDetailsResponseDTO> orders = orderService.getAllOrdersUnderAgent(agent);
            if (orders.isEmpty()) {
                logger.info("No orders found for agent: {}", agent.getId());
                return ResponseEntity.ok(Collections.emptyList());
            }

            logger.info("Successfully retrieved {} orders for agent: {}",
                    orders.size(), agent.getId());
            return ResponseEntity.ok(orders);

        } catch (EntityNotFoundException e) {
            logger.error("Entity not found error", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (SecurityException e) {
            logger.error("Security error", e);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Access denied");

        } catch (Exception e) {
            logger.error("Unexpected error while processing order list request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred");
        }
    }

}
