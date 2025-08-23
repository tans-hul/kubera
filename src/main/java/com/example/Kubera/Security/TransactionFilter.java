package com.example.Kubera.Security;

import com.example.Kubera.Entity.Transactions.KuberaTrx;
import com.example.Kubera.constants.enums.KuberaTrxStatus;
import com.example.Kubera.repositories.transactions.KuberaTrxRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
@Slf4j
public class TransactionFilter extends OncePerRequestFilter {
    @Autowired
    private KuberaTrxRepository transactionRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String trxNumber = generateTransactionNumber();
        MDC.put("trxNumber", trxNumber);
        log.info(trxNumber);
        // Persist transaction record
        KuberaTrx trx = new KuberaTrx();
        trx.setTransactionNumber(trxNumber);
        trx.setCreatedAt(Instant.now());

        try {
            filterChain.doFilter(request, response);
        }catch (Exception e) {
            log.error("Error processing transaction: {}", trxNumber);
            trx.setStatus(KuberaTrxStatus.FAILED);
            trx.setErrorMessage(e.getMessage());
//            transactionRepo.save(trx);
            throw e;

        } finally {
            MDC.remove("trxNumber");
        }
    }

    // Example transaction number generator
    private String generateTransactionNumber() {
        return UUID.randomUUID().toString();
    }
}
