package com.example.Kubera.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "artist_info", indexes = {
        @Index(name = "idx_artist_username", columnList = "username", unique = true)
})
@Data
public class ArtistInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    private String address;

    @Column(name = "phone_number")
    private String phoneNumber;

    @OneToOne
    @JoinColumn(name = "artist_wallet", columnDefinition = "uuid")
    private ArtistWallet artistWallet;

    @ManyToOne
    @JoinColumn(name = "agent_id", columnDefinition = "uuid")
    private AgentInfo agent;

    @OneToMany(mappedBy = "artist")
    private Set<DesignInfo> designs = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArtistInfo that = (ArtistInfo) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}