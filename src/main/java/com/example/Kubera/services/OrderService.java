package com.example.Kubera.services;

import com.example.Kubera.Entity.OrderTable;
import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.dto.OrderUpdateDTO;
import com.example.Kubera.dto.responses.OrderDetailsResponseDTO;
import com.example.Kubera.repositories.OrderRepository;
import com.example.Kubera.services.CommanService.PaymentServices;
import com.example.Kubera.services.CommanService.Utilities;
import jakarta.persistence.EntityNotFoundException;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private Utilities utils;

    @Autowired
    private JewellerService jewellerService;

    @Autowired
    private ArtistService artistService;

    @Autowired
    private DesignService designService;

    @Autowired
    private PaymentServices paymentServices;

    @Autowired
    private ProductInfoService productInfoService;

    private OrderTable getOrderDetails(String orderId) {
        return orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
    }

    public OrderDetailsResponseDTO getOrderDetailResponse(String orderId) {
        try {
            // Validate input
            utils.validateOrderId(orderId);

            // Get order with all required associations
            OrderTable order = getOrderDetails(orderId);

            // Build response DTO
            return buildOrderDetailsResponse(order);

        } catch (IllegalArgumentException e) {
            logger.error("Invalid order ID format: {}", orderId, e);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order ID format: " + orderId
            );
        } catch (EntityNotFoundException e) {
            logger.error("Order not found: {}", orderId, e);
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found with ID: " + orderId
            );
        } catch (Exception e) {
            logger.error("Error processing order details for ID {}: {}", orderId, e.getMessage(), e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error retrieving order details"
            );
        }
    }
    public OrderDetailsResponseDTO buildOrderDetailsResponse(OrderTable order) {
        return OrderDetailsResponseDTO.builder()
                // Basic order information
                .orderId(order.getId())
                .orderNumber(utils.generateOrderNumber(order))
                .orderDate(order.getOrderDate())
                .orderStatus(order.getOrderStatus())
                .orderStatusDisplay(utils.getDisplayStatus(order.getOrderStatus()))

                // Payment and fulfillment status
                .isPaid(order.isPaid())
                .isTokenPaid(order.isTokenPaid())
                .isFulfilled(OrderConstants.SHIPPED.equals(order.getIsFulfilled()))
                .fulfillmentStatus(utils.determineFulfillmentStatus(order))

                // Associated entities
                .jeweller(jewellerService.buildJewellerInfo(order.getJeweller()))
                .artist(artistService.buildArtistInfoDTO(order.getArtist()))

                // Collections
                .products(productInfoService.buildProductsList(order.getProducts()))
                .payments(paymentServices.buildPaymentsList(order.getPaymentSet()))
                .orderUpdates(buildOrderUpdatesList(order))

                // Summary information
//                .paymentSummary(paymentServices.buildPaymentDetails(order.getPaymentSet().getFirst()))
//                .tracking(buildTrackingInfo(order))
//                .orderTotals(buildOrderTotals(order))

                // Additional information
                .estimatedDeliveryDate(utils.calculateEstimatedDelivery(order))
                .deliveryAddress(order.getJeweller().getAddress())
                .build();
    }


    public List<OrderUpdateDTO> buildOrderUpdatesList(OrderTable order) {
        // This would typically come from an order_updates table
        // Placeholder implementation based on order status
        List<OrderUpdateDTO> updates = new ArrayList<>();

        updates.add(OrderUpdateDTO.builder()
                .timestamp(order.getOrderDate().atStartOfDay())
                .status("ORDERED")
                .description("Order placed successfully")
                .updatedBy("SYSTEM")
                .location(order.getJeweller().getAddress())
                .isCompleted(true)
                .build());

        // Add more updates based on order progression
//        addStatusUpdates(updates, order);

        return updates.stream()
                .sorted((u1, u2) -> u2.getTimestamp().compareTo(u1.getTimestamp()))
                .collect(Collectors.toList());
    }




}
