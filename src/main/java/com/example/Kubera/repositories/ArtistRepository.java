package com.example.Kubera.repositories;

import com.example.Kubera.Entity.AgentInfo;
import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.OrderTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArtistRepository extends JpaRepository<ArtistInfo, UUID> {
    Optional<ArtistInfo> findByUsername(String username);
    Optional<ArtistInfo> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<ArtistInfo> findByAgent(AgentInfo agent);
    List<ArtistInfo> findByNameContainingIgnoreCase(String name);
    @Query("Select a from ArtistInfo a where a.agent.id = :agentId")
    List<ArtistInfo> findByAgentInfo(@Param("agentId") UUID agentId);
}
