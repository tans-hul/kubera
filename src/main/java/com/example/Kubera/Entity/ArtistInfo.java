package com.example.Kubera.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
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
    @JoinColumn(name = "artist_wallet", columnDefinition = "uuid", nullable = true)
    private ArtistWallet artistWallet;

    @ManyToOne
    @JoinColumn(name = "agent_id", columnDefinition = "uuid")
    private AgentInfo agent;

    @OneToMany(mappedBy = "artist")
    private Set<DesignInfo> designs = new HashSet<>();

}