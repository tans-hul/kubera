package com.example.Kubera.dto.responses;

import lombok.Data;

import java.math.BigDecimal;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetOrderListByJewellerRes {

    // Basic Order Information
    private UUID orderId;
    private String orderNumber; // Human-readable order number
    private String orderStatus;
    private String orderStatusDisplay; // User-friendly status
    private LocalDate orderDate;
    private String orderDateFormatted; // "15 Aug 2025" format

    // Artist Information
    private UUID artistId;
    private String artistName;
    private String artistEmail;
    private String artistPhone;

    // Payment Information
    private UUID latestPaymentId;
    private String paymentStatus;
    private boolean isTokenPaid;
    private boolean isFullyPaid;

    // Financial Details
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private BigDecimal tokenAmount;
    private BigDecimal serviceCharges;
    private BigDecimal deliveryCharges;
    private BigDecimal tax;
    private String formattedTotalAmount; // "₹25,000"

    // Order Summary
    private int totalProducts;
    private List<OrderProductSummaryDTO> productSummary;

    // Fulfillment Status
    private boolean isFulfilled;
    private String fulfillmentStatus;

    // Additional Info
    private String priority; // "HIGH", "MEDIUM", "LOW"
    private LocalDate estimatedDeliveryDate;
    private String deliveryAddress;

    // For tracking/quick actions
    private boolean hasActiveIssues;
    private String lastUpdateStatus;
    private LocalDate lastUpdateDate;
}
