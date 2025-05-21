package com.example.Kubera.repositories;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.OrderTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentRepository extends JpaRepository<AgentInfo, UUID> {
    Optional<AgentInfo> findByUsername(String username);
    Optional<AgentInfo> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<AgentInfo> findByNameContainingIgnoreCase(String name);

}

