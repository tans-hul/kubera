package com.example.Kubera.Entity.adminControllers;

import com.example.Kubera.Entity.ArtistWallet;
import com.example.Kubera.Entity.JewellerWallet;
import com.example.Kubera.dto.WalletChange.WalletAddOrDedMoneyReq;
import com.example.Kubera.dto.requests.JewellerWalletRequest;
import com.example.Kubera.services.ArtistWalletService;
import com.example.Kubera.services.JewellerWalletService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/wallet")
//@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class JewellerAdminController {
    private static final Logger logger = LoggerFactory.getLogger(JewellerAdminController.class);

    private final JewellerWalletService jewellerWalletService;
    private final ArtistWalletService artistWalletService;

    @PostMapping("/jeweller/add")
    public ResponseEntity<?> addJewellerFunds(@RequestBody JewellerWalletRequest request) {
        logger.info("Admin adding funds for jeweller wallet: {}", request.getWalletId());
        JewellerWallet wallet = jewellerWalletService.addFunds(request);
        return ResponseEntity.ok()
                .body(Map.of(
                        "message", "Funds added successfully",
                        "newBalance", wallet.getBalance()
                ));
    }

    @PostMapping("/jeweller/deduct")
    public ResponseEntity<?> deductJewellerFunds(@RequestBody JewellerWalletRequest request) {
        logger.info("Admin deducting funds from jeweller wallet: {}", request.getWalletId());
        JewellerWallet wallet = jewellerWalletService.deductFunds(request);
        return ResponseEntity.ok()
                .body(Map.of(
                        "message", "Funds deducted successfully",
                        "newBalance", wallet.getBalance()
                ));
    }

    @PostMapping("/artist/add")
    public ResponseEntity<?> addArtistFunds(@RequestBody WalletAddOrDedMoneyReq request) {
        logger.info("Admin adding funds for artist wallet: {}", request.getWalletId());
        ArtistWallet wallet = artistWalletService.addMoneyToWallet(request);
        return ResponseEntity.ok()
                .body(Map.of(
                        "message", "Funds added successfully",
                        "newBalance", wallet.getBalance()
                ));
    }

    @PostMapping("/artist/deduct")
    public ResponseEntity<?> deductArtistFunds(@RequestBody WalletAddOrDedMoneyReq request) {
        logger.info("Admin deducting funds from artist wallet: {}", request.getWalletId());
        ArtistWallet wallet = artistWalletService.DeductMoneyToWallet(request);
        return ResponseEntity.ok()
                .body(Map.of(
                        "message", "Funds deducted successfully",
                        "newBalance", wallet.getBalance()
                ));
    }
}