package com.example.Kubera.repositories;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.DesignInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DesignRepository extends JpaRepository<DesignInfo, UUID> {
//    List<DesignInfo> findByArtist(ArtistInfo artist);
//    List<DesignInfo> findByDesignNameContainingIgnoreCase(String designName);
//    List<DesignInfo> findByArtistAndDesignNameContainingIgnoreCase(ArtistInfo artist, String designName);

//    @Query("SELECT d FROM DesignInfo d WHERE " +
//            "LOWER(d.designName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//            "LOWER(d.designDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
//    List<DesignInfo> searchDesigns(@Param("searchTerm") String searchTerm);
//        @Query("SELECT d FROM DesignInfo d WHERE d.isCustom = false")
        @Query("SELECT d FROM DesignInfo d")
        List<DesignInfo> findAllNonCustomDesigns();

}
