package com.example.Kubera.services;

import com.example.Kubera.Entity.*;
import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.dto.requests.JewellerOrderDesignRequest;
import com.example.Kubera.dto.requests.JewellerOrderReq;
import com.example.Kubera.repositories.*;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Service
public class JewellerService {


    private static final Logger logger = LoggerFactory.getLogger(JewellerService.class);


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

    @Autowired
    private ProductInfoRepository productInfoRepository;
    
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
            //create a for loop for the set of product Id I am getting
            Set<JewellerOrderDesignRequest> desigReqs = jor.getDesignIds();
            Set<ProductInfo> productDetails = null;
            Set<PaymentsTable> productPayments = null;
            OrderTable order = new OrderTable();

            desigReqs.forEach((designReq) -> {
                        DesignInfo design = designRepository.findById(designReq.getDesignId())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Design not found"));
                        BigDecimal designTotal = design.getPrice().multiply(BigDecimal.valueOf(designReq.getQuantity()));
                        BigDecimal subtotal = BigDecimal.ZERO;
                        subtotal = subtotal.add(designTotal);

                        ProductInfo singleProd = new ProductInfo();

                // Calculate taxes (3% tax and 1% service charge)
                        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.03)); // 3% tax
                        BigDecimal serviceTax = subtotal.multiply(BigDecimal.valueOf(0.01)); // 1% service tax
                        BigDecimal totalAmount = subtotal.add(tax).add(serviceTax);
                        PaymentsTable payment = new PaymentsTable();
                        payment.setTotalAmount(subtotal);
                        payment.setTax(tax);
                        payment.setServiceCharges(serviceTax);
                        payment.setTotalAmount(totalAmount);
                        payment.setPaymentStatus(OrderConstants.PAYMENT_PENDING); // Initially unpai// Initially token unpaid
                        payment = paymentRepository.save(payment);
                        productPayments.add(payment);

                        //setting values of ProductInfo Table
                        singleProd.setFulfilledSingle(false);
                        singleProd.setJewellerGold(designReq.isJewellerGold());
                        singleProd.setContractDesign(designReq.isNewContract());
                        singleProd.setExistingDesign(singleProd.isExistingDesign());
                        singleProd.setPayment(payment);
                        singleProd.setDesign(design);
                        singleProd.setPaid(false);
                        singleProd.setOrderStatus(OrderConstants.ORDER_PLACED);
                        singleProd.setOrderDescription(designReq.getOrderDescription());
                        singleProd.setTokenPaid(false);

                        singleProd = productInfoRepository.save(singleProd);
                        productDetails.add(singleProd);


            });
            order.setOrderDate(LocalDate.now());
            order.setJeweller(jeweller);
            order.setArtist(artist);

            order.setIsFulfilled(OrderConstants.ORDER_PLACED);//TODO different constants for Order Placed

            order.setProducts(productDetails);
            order.setPaid(getIfOrdersArePaid(productDetails));
            order.setOrderStatus(OrderConstants.ORDER_PLACED);
            order.setTokenPaid(getIfOrdersTokenPaid(productDetails));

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

    private boolean getIfOrdersArePaid(Set<ProductInfo> prodInfo){
        boolean isPaid = true;
        for (ProductInfo product : prodInfo) {
            if (product.getPayment().getPaymentStatus().equals(OrderConstants.PAYMENT_PENDING)) {
                return false;
            }
            if (!product.isPaid()) {
                return false;
            }
        }
        return true;
    }
    private boolean getIfOrdersTokenPaid(Set<ProductInfo> prodInfo){
        for (ProductInfo product : prodInfo) {
            if (!product.isTokenPaid()) {
                return false;
            }
        }
        return true;
    }

    public JewellersInfo getJewellerById(Long jewellerId) {
        return jewellerRepository.findById(jewellerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweller not found"));
    }


}
