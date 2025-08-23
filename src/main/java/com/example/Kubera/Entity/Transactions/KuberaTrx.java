package com.example.Kubera.Entity.Transactions;

import com.example.Kubera.constants.enums.KuberaTrxStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Data
public class KuberaTrx {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    private String userType;

    private String transactionType;

    private String transactionNumber;

    private Instant createdAt;

    @Enumerated(EnumType.STRING) // Persist enum as string, not ordinal
    private KuberaTrxStatus status; // Use the enum type here

    private String errorMessage;

}