package com.example.Kubera.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "agent_info", indexes = {
        @Index(name = "idx_agent_username", columnList = "username", unique = true),
        @Index(name = "idx_agent_email", columnList = "email", unique = true),
})public class AgentInfo {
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

    @OneToMany(mappedBy = "agent")
    private List<JewellersInfo> jewellers = new ArrayList<>();

    @OneToMany(mappedBy = "agent")
    private List<ArtistInfo> artists = new ArrayList<>();


}