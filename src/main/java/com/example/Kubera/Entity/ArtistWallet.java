package com.example.Kubera.Entity;

import com.example.Kubera.Entity.BankDetails.BankAccount;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "artist_wallet")
@Data
public class ArtistWallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "artist_id", nullable = false, unique = true)
    private ArtistInfo artist;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "primary_bank_account_id", nullable = false)
    private BankAccount primaryBankAccount;
}
