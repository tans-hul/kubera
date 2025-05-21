package com.example.Kubera.repositories.BankDetails;

import com.example.Kubera.Entity.BankDetails.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BankDetails extends JpaRepository<BankAccount, UUID>{

}
