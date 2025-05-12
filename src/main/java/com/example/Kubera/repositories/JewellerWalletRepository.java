package com.example.Kubera.repositories;

import com.example.Kubera.Entity.JewellerWallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JewellerWalletRepository extends JpaRepository<JewellerWallet, Long> {
    boolean existsByJewellerId(Long jewellerId);
}