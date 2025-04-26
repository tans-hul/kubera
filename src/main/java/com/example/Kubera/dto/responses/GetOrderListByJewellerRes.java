package com.example.Kubera.dto.responses;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetOrderListByJewellerRes {
    private Long orderId;
    private String orderStatus;
    private Long paymentId;
    private String paymentStatus;
    private String artistName;
    private boolean isTokenPaid;
    private BigDecimal totalAmount;
    private BigDecimal tokenAmount;
    private BigDecimal serviceCharges;
    private BigDecimal deliveryCharges;
    private String orderDate;
    private BigDecimal tax;
}
