package com.example.Kubera.services;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.OrderTable;
import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.dto.OrderUpdateDTO;
import com.example.Kubera.dto.responses.OrderDetailsResponseDTO;
import com.example.Kubera.repositories.OrderRepository;
import com.example.Kubera.services.CommanService.PaymentServices;
import com.example.Kubera.services.CommanService.Utilities;
import jakarta.persistence.EntityNotFoundException;
import org.aspectj.weaver.loadtime.Agent;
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
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    public List<OrderDetailsResponseDTO> getAllOrdersUnderAgent(AgentInfo agentInfo) {
        logger.info("Fetching orders for agent: {}", agentInfo.getId());

        if (agentInfo == null) {
            logger.error("Agent info is null");
            throw new IllegalArgumentException("Agent information cannot be null");
        }

        List<OrderTable> allOrders = new ArrayList<>();

        try {
            // Fetch jeweller orders
            List<JewellersInfo> jewellers = agentInfo.getJewellers();
            if (jewellers != null && !jewellers.isEmpty()) {
                logger.debug("Fetching orders for {} jewellers", jewellers.size());
                for (JewellersInfo jeweller : jewellers) {
                    try {
                        List<OrderTable> jewellerOrders = orderRepository.findByJeweller(jeweller);
                        allOrders.addAll(jewellerOrders);
                        logger.debug("Found {} orders for jeweller {}",
                                jewellerOrders.size(), jeweller.getId());
                    } catch (Exception e) {
                        logger.error("Error fetching orders for jeweller {}: {}",
                                jeweller.getId(), e.getMessage());
                        // Continue processing other jewellers
                    }
                }
            }

            // Fetch artist orders
            List<ArtistInfo> artists = agentInfo.getArtists();
            if (artists != null && !artists.isEmpty()) {
                logger.debug("Fetching orders for {} artists", artists.size());
                for (ArtistInfo artist : artists) {
                    try {
                        List<OrderTable> artistOrders = getOrdersByArtist(artist);
                        allOrders.addAll(artistOrders);
                        logger.debug("Found {} orders for artist {}",
                                artistOrders.size(), artist.getId());
                    } catch (Exception e) {
                        logger.error("Error fetching orders for artist {}: {}",
                                artist.getId(), e.getMessage());
                        // Continue processing other artists
                    }
                }
            }

            // Remove duplicates and sort
            List<OrderTable> uniqueOrders = allOrders.stream()
                    .distinct()
                    .sorted((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()))
                    .collect(Collectors.toList());

            logger.info("Successfully retrieved {} unique orders for agent {}",
                    uniqueOrders.size(), agentInfo.getId());

            // Convert to DTOs
            List<OrderDetailsResponseDTO> orderDTOs = new ArrayList<>();
            for (OrderTable order : uniqueOrders) {
                try {
                    orderDTOs.add(buildOrderDetailsResponse(order));
                } catch (Exception e) {
                    logger.error("Error building response DTO for order {}: {}",
                            order.getId(), e.getMessage());
                    // Continue processing other orders
                }
            }

            return orderDTOs;

        } catch (Exception e) {
            logger.error("Failed to fetch orders for agent {}: {}",
                    agentInfo.getId(), e.getMessage(), e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve orders: " + e.getMessage()
            );
        }
    }



    public List<OrderTable> getOrdersByArtist(ArtistInfo artist) {
        try {
            return orderRepository.findByArtist(artist);
        } catch (Exception e) {
            logger.error("Error fetching orders for artist ID {}: {}", artist.getId(), e.getMessage(), e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to retrieve orders for artist ID: " + artist.getId()
            );
        }
    }




}
