package com.example.Kubera.Entity;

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

    @OneToOne(mappedBy = "payment")
    private OrderTable order;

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
    private String paymentStatus;


}
