package com.example.Kubera.services;

import com.example.Kubera.Entity.DesignInfo;
import com.example.Kubera.repositories.DesignRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.source.InvalidConfigurationPropertyValueException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponse;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DesignService {
    @Autowired
    DesignRepository designRepository;

    public ResponseEntity<?> getList() {
        try {
            List<DesignInfo> designList = designRepository.findAll();

            if (designList.isEmpty()) {
                throw new InvalidConfigurationPropertyValueException("No designs found",designList,"");
            }

            return new ResponseEntity<>(designList, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.NOT_FOUND);

        }
    }

}
