package com.example.Kubera.Entity;

import com.example.Kubera.constants.enums.PaymentMethod;
import com.example.Kubera.constants.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments_table", indexes = {
        @Index(name = "idx_payment_order", columnList = "order_id")
})
@Data
public class PaymentsTable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @OneToOne(mappedBy = "payment")
    private ProductInfo product;

    @ManyToOne
    @JoinColumn(name = "order_id", columnDefinition = "uuid")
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
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Column(name = "payment_method")
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Column(name = "payment_date")
    @CreationTimestamp
    private LocalDateTime paymentDate;

    @Column(name = "transaction_id", unique = true)
    private String transactionId;

    @Column(name = "notes", length = 500)
    private String notes;


}
