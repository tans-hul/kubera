package com.example.Kubera.controllers;

import com.example.Kubera.dto.responses.OrderDetailsResponseDTO;
import com.example.Kubera.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrdersController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderDetailsResponseDTO> getOrderDetails(@PathVariable String orderId) {
        OrderDetailsResponseDTO orderDetails = orderService.getOrderDetailResponse(orderId);
        return ResponseEntity.ok(orderDetails);
    }
}
