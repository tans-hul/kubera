package com.example.Kubera.repositories;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.JewellersInfo;
import com.example.Kubera.Entity.OrderTable;
import org.hibernate.query.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<OrderTable, UUID> {
    @Query("SELECT o FROM OrderTable o WHERE o.artist.id = :artistId")
    List<OrderTable> findOrdersByArtistId(@Param("artist_id") UUID artist_id);

    @Query("SELECT o FROM OrderTable o WHERE o.jeweller.id = :jeweller_id")
    List<OrderTable> findOrderByJewellerId(@Param("jeweller_id") UUID jeweller_id);


    List<OrderTable> findByJeweller(JewellersInfo jeweller);
    List<OrderTable> findByArtist(ArtistInfo artist);
//    List<OrderTable> findByIsPaidAndJeweller(boolean isPaid, JewellersInfo jeweller);
//    List<OrderTable> findByIsFulfilledAndArtist(boolean isFulfilled, ArtistInfo artist);
//
//    @Query("SELECT o FROM OrderTable o WHERE o.jeweller = :jeweller AND " +
//            "(o.isFulfilled = :fulfilled OR o.isPaid = :paid)")
//    List<OrderTable> findJewellerOrders(
//            @Param("jeweller") JewellersInfo jeweller,
//            @Param("fulfilled") boolean fulfilled,
//            @Param("paid") boolean paid
//    );
//
//    @Query("SELECT o FROM OrderTable o WHERE o.artist = :artist AND " +
//            "(o.isFulfilled = :fulfilled OR o.isPaid = :paid)")
//    List<OrderTable> findArtistOrders(
//            @Param("artist") ArtistInfo artist,
//            @Param("fulfilled") boolean fulfilled,
//            @Param("paid") boolean paid
//    );
}