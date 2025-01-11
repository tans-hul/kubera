package com.example.Kubera.services;

import com.example.Kubera.Entity.*;
import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.dto.JewellerOrderReq;
import com.example.Kubera.repositories.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;


public class JewellerService {

    @Autowired
    private JewellerRepository jewellerRepository;


    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private DesignRepository designRepository;

    @Autowired
    private PaymentRepository paymentRepository;
    
    @Transactional
    public ResponseEntity<?> placeOrder(JewellerOrderReq jor){

        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String loggedInUsername;

            if (principal instanceof UserDetails) {
                loggedInUsername = ((UserDetails) principal).getUsername(); // Authenticated username
            } else {
                loggedInUsername = principal.toString();
            }
            JewellersInfo jeweller = jewellerRepository.findById(jor.getJwellerid())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweller not found"));

            if (!loggedInUsername.equals(jeweller.getUsername()) ) { ///  check if Loggedn in user is Jeweller or not TODO add auth if the user is
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to place this order");
            }

            ArtistInfo artist = artistRepository.findById(jor.getArtistId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artist not found"));

            DesignInfo design = designRepository.findById(jor.getDesignId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Design not found"));
            PaymentsTable payment = new PaymentsTable();
            OrderTable order = new OrderTable();

            payment.setPaymentStatus(OrderConstants.PAYMENT_PENDING);
            BigDecimal TotalAmount = design.getPrice();
            BigDecimal Token;
            BigDecimal totalAmount = design.getPrice();
            BigDecimal tokenAmount;

            if (totalAmount != null && totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                tokenAmount = totalAmount.multiply(BigDecimal.valueOf(0.05)); // 5% of total amount
            } else {
                tokenAmount = BigDecimal.valueOf(5000); // Default token amount
            }
            payment.setTotalAmount(totalAmount);
            payment.setTokenAmount(tokenAmount);

            BigDecimal tax = totalAmount.subtract(
                    totalAmount.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(103), 2, BigDecimal.ROUND_HALF_UP)
            );
            BigDecimal serviceTax = totalAmount.subtract(
                    totalAmount.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(101), 2, BigDecimal.ROUND_HALF_UP)
            );

            payment.setTax(tax);
            payment.setServiceCharges(serviceTax);
            payment.setDeliveryCharges(BigDecimal.valueOf(10000));

            payment = paymentRepository.save(payment);

            order.setJeweller(jeweller);
            order.setArtist(artist);
            order.setTokenPaid(false);
            order.setOrderDate(LocalDate.now());
            order.setPaid(false);
            order.setOrderDescription(jor.getOrderDescription());
            order.setDesign(design);
            //set Date as currentDate
            order.setOrderDate(LocalDate.now());
            order.setIsFulfilled("No");
            order.setOrderStatus(OrderConstants.ORDER_PLACED);

            order.setPayment(payment);
            order = orderRepository.save(order);
            return ResponseEntity.ok(order);

        }
        catch (ResponseStatusException ex) {
            // Custom exceptions like Not Found
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
        } catch (Exception ex) {
            // Generic exception handler
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    "An unexpected error occurred: " + ex.getMessage()
            );
        }
        //get JwellerInfo from jewerller RepoJ



    }
}
