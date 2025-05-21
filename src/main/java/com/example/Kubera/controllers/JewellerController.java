package com.example.Kubera.controllers;

import com.example.Kubera.Entity.JewellerWallet;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.dto.requests.GetJewellerOrderOrWalletReq;
import com.example.Kubera.dto.requests.JewellerOrderReq;
import com.example.Kubera.dto.responses.GetOrderListByJewellerRes;
import com.example.Kubera.services.JewellerService;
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
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jeweller")
@CrossOrigin(origins = "*")
public class JewellerController {


    @Autowired
    private JewellerService jewellerService;

    @PostMapping("/order")
    public ResponseEntity<?> placeOrder(JewellerOrderReq jewellerOrderReq){
        return jewellerService.placeOrder(jewellerOrderReq);
    }

    @PostMapping("/get-orders")
    @PreAuthorize("hasRole('JEWELLER') or hasRole('AGENT')")
    public ResponseEntity<?> getOrders(@RequestBody(required = false) GetJewellerOrderOrWalletReq request) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String loggedInUsername = principal instanceof UserDetails ?
                    ((UserDetails) principal).getUsername() :
                    principal.toString();

            Collection<? extends GrantedAuthority> authorities =
                    SecurityContextHolder.getContext().getAuthentication().getAuthorities();
            boolean isAgent = authorities.stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));

            String jewellerId;

            if (isAgent) {
                if (request == null || request.getJewellerId() == null) {
                    return ResponseEntity
                            .status(HttpStatus.BAD_REQUEST)
                            .body("Jeweller ID is required for agent users");
                }
                jewellerId = request.getJewellerId();
            } else {
                // For jeweller, get ID from their token/username
                JewellersInfo jeweller = jewellerService.findByUsername(loggedInUsername);
                jewellerId = jeweller.getId().toString();
            }

            List<GetOrderListByJewellerRes> orders = jewellerService.getAllOrders(jewellerId);

            if (orders.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NO_CONTENT)
                        .build();
            }

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(orders);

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
