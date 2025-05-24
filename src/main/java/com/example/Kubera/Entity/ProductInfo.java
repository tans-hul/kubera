package com.example.Kubera.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "product", indexes = {
        @Index(name = "idx_product_design", columnList = "design_id"),
        @Index(name = "idx_product_payment", columnList = "payment_id"),
        @Index(name = "idx_product_order", columnList = "order_id")
})
@Data
public class ProductInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "design_id", columnDefinition = "uuid", nullable = false)
    private DesignInfo design;

    @Column(name = "order_description")
    private String orderDescription;

    @Column(name = "is_contract_design")
    private boolean isContractDesign;

    @Column(name = "is_jeweller_gold")
    private boolean isJewellerGold;

    @Column(name = "is_existing_design")
    private boolean isExistingDesign;

    @Column(name = "is_paid")
    private boolean isPaid;

    @Column(name = "is_token_paid")
    private boolean isTokenPaid;

    @Column(name = "order_status")
    private String orderStatus;

    @Column(name = "is_fulfilled_single")
    private boolean isFulfilledSingle;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "payment_id", columnDefinition = "uuid")
    private PaymentsTable payment;

    @ManyToOne
    @JoinColumn(name = "order_id", columnDefinition = "uuid")
    private OrderTable order;
}

