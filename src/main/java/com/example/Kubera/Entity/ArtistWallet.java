package com.example.Kubera.Entity;

import com.example.Kubera.Entity.BankDetails.BankAccount;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "artist_wallet", indexes = {
        @Index(name = "idx_wallet_artist", columnList = "artist_id", unique = true)
})
@Data
public class ArtistWallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "artist_id")
    private ArtistInfo artist;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArtistWallet that = (ArtistWallet) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
