package com.example.Kubera.services;

import com.example.Kubera.Entity.ArtistWallet;
import com.example.Kubera.dto.WalletChange.WalletAddOrDedMoneyReq;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.ArtistWalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
@Service
public class ArtistWalletService {
    @Autowired
    private ArtistWalletRepository artistWalletRepository;

    @Autowired
    private ArtistRepository artistRepository;



    public ResponseEntity<?> addMoneyToWallet(WalletAddOrDedMoneyReq walletAddOrDedMoneyReq){
        ArtistWallet artistWallet = artistWalletRepository.getReferenceById(walletAddOrDedMoneyReq.getWalletId());
        if(artistWallet.getArtist() == artistRepository.getReferenceById(walletAddOrDedMoneyReq.getArtistId())){
            BigDecimal amm = walletAddOrDedMoneyReq.getAmmount();
            artistWallet.setBalance( artistWallet.getBalance().add(amm));
            artistWalletRepository.save(artistWallet);
            return new ResponseEntity<>("Money added Succesfully",HttpStatusCode.valueOf(200));
        }
        else{
            return new ResponseEntity<>("Wallet doesn't Belong to Artist ", HttpStatusCode.valueOf(310));
        }

    }
    public ResponseEntity<?> DeductMoneyToWallet(WalletAddOrDedMoneyReq walletAddOrDedMoneyReq){
        ArtistWallet artistWallet = artistWalletRepository.getReferenceById(walletAddOrDedMoneyReq.getWalletId());
        if(artistWallet.getArtist() == artistRepository.getReferenceById(walletAddOrDedMoneyReq.getArtistId())){
            BigDecimal amm = walletAddOrDedMoneyReq.getAmmount();
            artistWallet.setBalance( artistWallet.getBalance().subtract(amm));
            artistWalletRepository.save(artistWallet);
            return new ResponseEntity<>("Money Deducted Succesfully",HttpStatusCode.valueOf(200));
        }
        else{
            return new ResponseEntity<>("Wallet doesn't Belong to Artist ", HttpStatusCode.valueOf(310));
        }

    }


    public ResponseEntity<ArtistWallet> addWalletToArtist(ArtistWallet artistWallet) {
        try {
            ArtistWallet artistWall = artistWalletRepository.save(artistWallet);
            return new ResponseEntity<>(artistWall, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(artistWallet, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
