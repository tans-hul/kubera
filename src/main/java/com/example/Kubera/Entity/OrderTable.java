package com.example.Kubera.Entity;

import com.example.Kubera.constants.enums.OrderStatus;
import jakarta.persistence.*;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "order_table", indexes = {
        @Index(name = "idx_order_jeweller", columnList = "jeweller_id"),
        @Index(name = "idx_order_artist", columnList = "artist_id"),
        @Index(name = "idx_order_status", columnList = "order_status")
})@Data
public class OrderTable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "jeweller_id", columnDefinition = "uuid")
    private JewellersInfo jeweller;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id", columnDefinition = "uuid")
    private List<PaymentsTable> paymentSet = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "artist_id", columnDefinition = "uuid")
    private ArtistInfo artist;

    @Column(name = "is_fulfilled")
    private String isFulfilled;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<ProductInfo> products = new ArrayList<>();

    @Column(name = "is_paid")
    private boolean isPaid;

    @Column(name = "is_token_paid")
    private boolean isTokenPaid;

    @Column(name = "order_status")
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    @Column(name = "order_date")
    private LocalDate orderDate;
}
