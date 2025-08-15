package com.example.Kubera.services;

import com.example.Kubera.Entity.ArtistInfo;
import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.Entity.ProductInfo;
import com.example.Kubera.custumExceptions.DatabaseOperationException;
import com.example.Kubera.custumExceptions.ResourceNotFoundException;
import com.example.Kubera.custumExceptions.ServiceException;
import com.example.Kubera.dto.ArtistInfoDTO;
import com.example.Kubera.dto.requests.DesignUploadReq;
import com.example.Kubera.dto.requests.UpdateProductByArtistReq;
import com.example.Kubera.repositories.ArtistRepository;
import com.example.Kubera.repositories.ProductInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ArtistService {
    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private DesignService designService;


    public ProductInfo getUpdatedProductInfoFromUpdateProdReq(UpdateProductByArtistReq updateProductByArtistReq){
        ProductInfo productInfo = productInfoRepository.findById(UUID.fromString(updateProductByArtistReq.getProductId())).orElseThrow(
                () -> new RuntimeException("Product with ID " + updateProductByArtistReq.getProductId() + " does not exist.")
        );
        if(updateProductByArtistReq.getOrderStatus() != null)productInfo.setOrderStatus(updateProductByArtistReq.getOrderStatus());
        productInfo.setFulfilledSingle(updateProductByArtistReq.isFulfilledSingle());
        return productInfo;
    }


    public ArtistInfo findByUsername(String username) {
        try {
            return artistRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Artist not found with username: " + username));
        } catch (ResourceNotFoundException e) {
            // Specific exception for when the artist is not found
            throw e;
        } catch (DataAccessException e) {
            // Handle database access issues
            throw new DatabaseOperationException("Database error while finding artist by username: " + username, e);
        } catch (Exception e) {
            // Generic exception handler for unexpected errors
            throw new ServiceException("Unexpected error while finding artist by username: " + username, e);
        }
    }

    public ArtistInfoDTO getArtistInfoById(UUID id) {
        try {
            Optional<ArtistInfo> artist = artistRepository.findById(id);
            ArtistInfo artistInf = artist.orElseThrow(() ->
                    new ResourceNotFoundException("Artist not found with id: " + id));
            return new ArtistInfoDTO(
                    artistInf.getId(),
                    artistInf.getUsername(),
                    artistInf.getEmail(),
                    artistInf.getPhoneNumber()
            );        } catch (ResourceNotFoundException e) {
            // Handle not found case
            throw e;
        } catch (DataAccessException e) {
            // Handle database access issues
            throw new DatabaseOperationException("Database error while retrieving artist info for username: " + id.toString(), e);
        } catch (Exception e) {
            // Generic exception handler for unexpected errors
            throw new ServiceException("Unexpected error while retrieving artist info for username: " + id.toString(), e);
        }
    }

    public ArtistInfoDTO buildArtistInfoDTO(ArtistInfo artistInfo){
        if (artistInfo == null) {
            throw new ResourceNotFoundException("Artist not found");
        }
        return ArtistInfoDTO.builder()
                .artistId(artistInfo.getId())
                .artistName(artistInfo.getName())
                .email(artistInfo.getEmail())
                .phone(artistInfo.getPhoneNumber())
        .build();

    }




}
