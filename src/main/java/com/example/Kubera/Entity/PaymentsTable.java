package com.example.Kubera.Entity;

import com.example.Kubera.constants.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "payments_table")
@Data
public class PaymentsTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_amount")
    private BigDecimal tokenAmount;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    private BigDecimal tax;

    @Column(name = "service_charges")
    private BigDecimal serviceCharges;

    @Column(name = "delivery_charges")
    private BigDecimal deliveryCharges;

    @Column(name = "payment_status")
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
}
