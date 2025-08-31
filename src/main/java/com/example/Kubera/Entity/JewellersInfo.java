package com.example.Kubera.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Objects;
import java.util.UUID;

@Data
@Entity
@Table(name = "jewellers_info", indexes = {
        @Index(name = "idx_jeweller_username", columnList = "username", unique = true),
        @Index(name = "idx_jeweller_email", columnList = "email", unique = true),
        @Index(name = "idx_jeweller_agent", columnList = "agent_id")
})
public class JewellersInfo {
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

    @Column(name = "address")
    private String address;

    @Column(name = "phone_number")
    private String phoneNumber;

    @ManyToOne
    @JoinColumn(name = "agent_id", columnDefinition = "uuid")
    private AgentInfo agent;
    @OneToOne(mappedBy = "jeweller")
    @JsonIgnore
    private JewellerWallet wallet;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JewellersInfo that = (JewellersInfo) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
