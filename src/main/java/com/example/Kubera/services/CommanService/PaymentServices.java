package com.example.Kubera.services.CommanService;

import com.example.Kubera.Entity.OrderTable;
import com.example.Kubera.Entity.PaymentsTable;
import com.example.Kubera.constants.enums.PaymentStatus;
import com.example.Kubera.dto.PaymentDetailsDTO;
import com.example.Kubera.dto.PaymentInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class PaymentServices {
    @Autowired
    private Utilities utils;


    public PaymentInfo getLatestPaymentInfo(OrderTable order) {
        if (order.getPaymentSet() == null || order.getPaymentSet().isEmpty()) {
            return new PaymentInfo(null, "NO_PAYMENT");
        }

        PaymentsTable latestPayment = order.getPaymentSet()
                .get(order.getPaymentSet().size() - 1);

        return new PaymentInfo(latestPayment.getId(), latestPayment.getPaymentStatus().name());
    }
    public List<PaymentDetailsDTO> buildPaymentsList(List<PaymentsTable> payments) {
        if (payments == null || payments.isEmpty()) {
            return new ArrayList<>();
        }

        return payments.stream()
                .map(this::buildPaymentDetails)
                .sorted((p1, p2) -> p2.getPaymentDate().compareTo(p1.getPaymentDate())) // Latest first
                .collect(Collectors.toList());
    }

    public PaymentDetailsDTO buildPaymentDetails(PaymentsTable payment) {
        if (payment == null) {
            return null;
        }

        return PaymentDetailsDTO.builder()
                .paymentId(payment.getId())
                .amount(payment.getTotalAmount().doubleValue())
//                .paymentType(payment.getPaymentMethod())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(PaymentStatus.valueOf(payment.getPaymentStatus() != null ? payment.getPaymentStatus().name() : "UNKNOWN"))
                .paymentDate(payment.getPaymentDate())
                .transactionId(payment.getTransactionId())
                .notes(payment.getNotes())
                .build();
    }


}
