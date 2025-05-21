package com.example.Kubera.repositories;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.PaymentsTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentsTable, UUID> {
//    List<PaymentsTable> findByOrderJeweller(JewellersInfo jeweller);
//    List<PaymentsTable> findByOrderArtist(ArtistInfo artist);

//    @Query("SELECT SUM(p.amount) FROM payments_table p WHERE p.jeweller = :jeweller")
//    BigDecimal getTotalPaymentsByJeweller(@Param("jeweller") JewellersInfo jeweller);
//
//    @Query("SELECT SUM(p.amount) FROM payments_table p WHERE p.artist = :artist")
//    BigDecimal getTotalPaymentsByArtist(ArtistInfo artist);
//    @Query("SELECT NEW com.yourpackage.dto.PaymentSummaryDTO(" +
//            "p.order.jeweller.name, COUNT(p), SUM(p.totalAmount)) " +
//            "FROM PaymentsTable p GROUP BY p.order.jeweller")
//    List<PaymentSummaryDTO> getPaymentSummaryByJeweller();
}

