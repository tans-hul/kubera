package com.example.Kubera.Entity;

import com.example.Kubera.constants.enums.OrderStatus;
import jakarta.persistence.*;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "order_table")
@Data
public class OrderTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "jeweller_id")
    private JewellersInfo jeweller;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id")
    private List<PaymentsTable> paymentSet = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "artist_id")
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
