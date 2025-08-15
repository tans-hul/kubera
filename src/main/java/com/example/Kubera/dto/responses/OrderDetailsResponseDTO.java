package com.example.Kubera.dto.responses;

import com.example.Kubera.constants.enums.OrderStatus;
import com.example.Kubera.dto.*;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailsResponseDTO {

    // Basic Order Information
    private UUID orderId;
    private String orderNumber; // Human readable order number
    private LocalDate orderDate;
    private OrderStatus orderStatus;
    private String orderStatusDisplay; // User-friendly status text

    // Fulfillment and Payment Status
    private boolean isPaid;
    private boolean isTokenPaid;
    private boolean isFulfilled;
    private String fulfillmentStatus; // "Pending", "In Progress", "Completed"

    // Parties Information
    private JewellerInfoDTO jeweller;
    private ArtistInfoDTO artist;

    // Products in the Order
    private List<ProductDetailsDTO> products;

    // Payment Information
    private List<PaymentDetailsDTO> payments;
    private PaymentSummaryDTO paymentSummary;

    // Tracking Information
    private TrackingInfoDTO tracking;

    // Order Timeline/Updates
    private List<OrderUpdateDTO> orderUpdates;

    // Estimated Delivery
    private LocalDate estimatedDeliveryDate;
    private String deliveryAddress;

    // Order Totals
    private OrderTotalsDTO orderTotals;
}
