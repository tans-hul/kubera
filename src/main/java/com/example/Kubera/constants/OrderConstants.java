package com.example.Kubera.constants;

public interface OrderConstants {

    // Order Statuses
    public static final String ORDER_PLACED = "ORDER_PLACED";
    public static final String PROCESSING = "PROCESSING";
    public static final String SHIPPED = "SHIPPED";
    public static final String DELIVERED = "DELIVERED";
    public static final String RETURN_REQUESTED = "RETURN_REQUESTED";
    public static final String RETURN_APPROVED = "RETURN_APPROVED";
    public static final String RETURN_REJECTED = "RETURN_REJECTED";
    public static final String RETURNED = "RETURNED";
    public static final String CANCELED = "CANCELED";
    public static final String REFUNDED = "REFUNDED";

    // Payment Statuses
    public static final String PAYMENT_PENDING = "PAYMENT_PENDING";
    public static final String PAYMENT_COMPLETED = "PAYMENT_COMPLETED";
    public static final String PAYMENT_FAILED = "PAYMENT_FAILED";
    public static final String PAYMENT_REFUNDED = "PAYMENT_REFUNDED";
    public static final String PAYMENT_DISPUTED = "PAYMENT_DISPUTED";

    // Additional Constants (if required)
    public static final String NOT_APPLICABLE = "NOT_APPLICABLE";

}
