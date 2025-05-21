package com.example.Kubera.repositories;

import com.example.Kubera.Entity.JewellerWallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JewellerWalletRepository extends JpaRepository<JewellerWallet, UUID> {
    boolean existsByJewellerId(UUID jewellerId);
}