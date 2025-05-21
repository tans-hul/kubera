package com.example.Kubera.services;


import com.example.Kubera.Entity.JewellerWallet;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.dto.requests.JewellerWalletRequest;
import com.example.Kubera.repositories.JewellerRepository;
import com.example.Kubera.repositories.JewellerWalletRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JewellerWalletService {
    private static final Logger logger = LoggerFactory.getLogger(JewellerWalletService.class);

    private final JewellerWalletRepository walletRepository;
    private final JewellerRepository jewellerRepository;

    @Transactional
    public JewellerWallet addFunds(JewellerWalletRequest request) {
        logger.info("Adding funds {} to wallet ID: {}", request.getAmount(), request.getWalletId());
        JewellerWallet wallet = getWallet(request.getWalletId(), request.getJewellerId());

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Invalid amount: {}", request.getAmount());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }

        BigDecimal newBalance = wallet.getBalance().add(request.getAmount());
        wallet.setBalance(newBalance);
        logger.info("Wallet {} new balance: {}", wallet.getId(), newBalance);
        return walletRepository.save(wallet);
    }

    @Transactional
    public JewellerWallet deductFunds(JewellerWalletRequest request) {
        logger.info("Deducting funds {} from wallet ID: {}", request.getAmount(), request.getWalletId());
        JewellerWallet wallet = getWallet(request.getWalletId(), request.getJewellerId());

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Invalid amount: {}", request.getAmount());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }

        if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
            logger.error("Insufficient funds in wallet {}: balance {} < request {}",
                    wallet.getId(), wallet.getBalance(), request.getAmount());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }

        BigDecimal newBalance = wallet.getBalance().subtract(request.getAmount());
        wallet.setBalance(newBalance);
        logger.info("Wallet {} new balance: {}", wallet.getId(), newBalance);
        return walletRepository.save(wallet);
    }

    private JewellerWallet getWallet(String walletId, String jewellerId) {
        logger.debug("Retrieving wallet ID: {} for jeweller ID: {}", walletId, jewellerId);
        JewellerWallet wallet = walletRepository.findById(UUID.fromString(walletId))
                .orElseThrow(() -> {
                    logger.error("Wallet not found: {}", walletId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found");
                });

        if (!wallet.getJeweller().getId().equals(jewellerId)) {
            logger.error("Unauthorized wallet access: wallet {} belongs to jeweller {}, not {}",
                    walletId, wallet.getJeweller().getId(), jewellerId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wallet does not belong to jeweller");
        }

        return wallet;
    }

    @Transactional
    public JewellerWallet createWallet(String jewellerId) {
        logger.info("Creating wallet for jeweller ID: {}", jewellerId);
        JewellersInfo jeweller = jewellerRepository.findById(UUID.fromString(jewellerId))
                .orElseThrow(() -> {
                    logger.error("Jeweller not found: {}", jewellerId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweller not found");
                });

        if (walletRepository.existsByJewellerId(UUID.fromString(jewellerId))) {
            logger.error("Wallet already exists for jeweller: {}", jewellerId);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Wallet already exists for this jeweller");
        }

        JewellerWallet wallet = new JewellerWallet();
        wallet.setJeweller(jeweller);
        wallet.setBalance(BigDecimal.ZERO);
        wallet = walletRepository.save(wallet);
        jeweller.setWallet(wallet);
        logger.info("Created wallet {} for jeweller {}", wallet.getId(), jewellerId);
        return wallet;
    }
}