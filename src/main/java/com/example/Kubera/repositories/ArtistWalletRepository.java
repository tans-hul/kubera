package com.example.Kubera.repositories;

import com.example.Kubera.Entity.ArtistWallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ArtistWalletRepository  extends JpaRepository<ArtistWallet, UUID> {
}
