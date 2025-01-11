package com.example.Kubera.Entity;

import jakarta.persistence.*;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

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

    @ManyToOne
    @JoinColumn(name = "artist_id")
    private ArtistInfo artist;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "payment_id")
    private PaymentsTable payment;

    @Column(name = "is_fulfilled")
    private String isFulfilled;

    @Column(name = "is_existing_design")
    private boolean isExistingDesign;

    @ManyToMany
    @JoinColumn(name = "design_id")
    private DesignInfo design;

    @Column(name = "is_contract_design")
    private boolean isContractDesign;

    @Column(name = "is_jweller_gold")
    private boolean isJwellerGold;


    @Column(name = "is_paid")
    private boolean isPaid;

    @Column(name = "is_token_paid")
    private boolean isTokenPaid;

    @Column(name = "order_status")
    private String orderStatus;

    @Column(name = "order_description")
    private String orderDescription;

    @Column(name = "order_date")
    private LocalDate orderDate;

}
