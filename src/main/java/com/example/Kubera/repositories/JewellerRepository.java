package com.example.Kubera.repositories;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.JewellersInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JewellerRepository extends JpaRepository<JewellersInfo, UUID> {
    Optional<JewellersInfo> findByUsername(String username);
    Optional<JewellersInfo> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<JewellersInfo> findByAgent(AgentInfo agent);
    List<JewellersInfo> findByNameContainingIgnoreCase(String name);
}
