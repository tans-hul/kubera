package com.example.Kubera.repositories.transactions;

import com.example.Kubera.Entity.Transactions.KuberaTrx;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KuberaTrxRepository extends JpaRepository<KuberaTrx, Long> {
}
