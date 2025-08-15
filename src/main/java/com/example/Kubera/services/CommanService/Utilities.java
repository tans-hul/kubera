package com.example.Kubera.services.CommanService;

import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.OrderTable;
import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.constants.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;


@Component
public class Utilities {
    public String generateOrderNumber(OrderTable order) {
        return "ORD-" + order.getOrderDate().getYear() + "-" +
                String.format("%03d", order.getId().toString().hashCode() % 1000);
    }
    public String getDisplayStatus(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Order Placed";
            case ACCEPTED -> "Confirmed";
            case IN_PROGRESS -> "In Progress";
            case READY_FOR_DELIVERY -> "Ready for Delivery";
            case DELIVERED -> "Delivered";
            case CANCELLED -> "Cancelled";
            default -> status.name();
        };
    }

    public String formatOrderDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
    }

    public String formatCurrency(BigDecimal amount) {
        if (amount == null) return "₹0";
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        return formatter.format(amount);
    }

    public String getPrimaryImageUrl(DesignInfo design) {
        if (design != null && design.getImagePaths() != null && !design.getImagePaths().isEmpty()) {
            return "/images/" + design.getImagePaths().get(0);
        }
        return null;
    }

    public String determineFulfillmentStatus(OrderTable order) {
        if ("FULFILLED".equals(order.getIsFulfilled())) {
            return "Completed";
        } else if (order.getProducts() != null &&
                order.getProducts().stream().anyMatch(ProductInfo::isFulfilledSingle)) {
            return "Partial";
        } else {
            return "Pending";
        }
    }

    public String determinePriority(OrderTable order) {
        // Logic to determine priority based on order value, date, customer type, etc.
        if (order.getOrderDate() != null &&
                order.getOrderDate().isBefore(LocalDate.now().minusDays(7))) {
            return "HIGH";
        }
        return "MEDIUM";
    }

    public LocalDate calculateEstimatedDelivery(OrderTable order) {
        // Logic to calculate estimated delivery based on products, customization, etc.
        return order.getOrderDate() != null ?
                order.getOrderDate().plusDays(14) : null;
    }

    public boolean checkForActiveIssues(OrderTable order) {
        // Logic to check for payment issues, delays, etc.
        return false; // Placeholder
    }
    public String formatWeightInfo(float weight) {
        if (weight > 0) {
            return String.format("%.2f grams", weight);
        }
        return null;
    }

    public String formatCaratsInfo(float carats) {
        if ( carats > 0) {
            return String.format("%.2f ct", carats);
        }
        return null;
    }

    public String getLastUpdateStatus(OrderTable order) {
        return order.getOrderStatus().name();
    }

    public LocalDate getLastUpdateDate(OrderTable order) {
        return order.getOrderDate(); // You might want to track this separately
    }
    public void validateOrderId(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }

        try {
            UUID.fromString(orderId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid UUID format for order ID: " + orderId);
        }
    }
//    public String buildAddress(JewellersInfo jeweller) {
//        StringBuilder address = new StringBuilder();
//        if (jeweller.getStreetAddress() != null) address.append(jeweller.getStreetAddress());
//        if (jeweller.getArea() != null) address.append(", ").append(jeweller.getArea());
//        return address.toString();
//    }

}
