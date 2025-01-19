package com.example.Kubera.repositories.BankDetails;

import com.example.Kubera.Entity.BankDetails.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankDetails extends JpaRepository<BankAccount,Long>{

}
