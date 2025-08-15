package com.example.Kubera.services;

import com.example.Kubera.Entity.*;
import com.example.Kubera.Helper.FinancialSummary;
import com.example.Kubera.constants.OrderConstants;
import com.example.Kubera.constants.enums.OrderStatus;
import com.example.Kubera.constants.enums.PaymentStatus;
import com.example.Kubera.dto.JewellerInfoDTO;
import com.example.Kubera.dto.PaymentInfo;
import com.example.Kubera.dto.requests.JewellerOrderDesignRequest;
import com.example.Kubera.dto.requests.JewellerOrderReq;
import com.example.Kubera.dto.responses.GetOrderListByJewellerRes;
import com.example.Kubera.dto.responses.OrderProductSummaryDTO;
import com.example.Kubera.repositories.*;
import com.example.Kubera.services.CommanService.FinancialSummaryServices;
import com.example.Kubera.services.CommanService.PaymentServices;
import com.example.Kubera.services.CommanService.Utilities;
import jakarta.transaction.Transactional;
import org.checkerframework.checker.units.qual.A;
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
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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

    @Autowired
    private JewellerWalletService walletService;

    @Autowired
    private FinancialSummaryServices financialSummaryServices;

    @Autowired
    private PaymentServices paymentServices;

    @Autowired
    private Utilities utils;

    public JewellersInfo findByUsername(String username) {
        return jewellerRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Jeweller not found with username: " + username
                ));
    }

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
            JewellersInfo jeweller = jewellerRepository.findById(UUID.fromString(jor.getJwellerid()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweller not found"));

            if (!loggedInUsername.equals(jeweller.getUsername()) ) { ///  check if Loggedn in user is Jeweller or not TODO add auth if the user is
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to place this order");
            }

            ArtistInfo artist = artistRepository.findById(UUID.fromString(jor.getArtistId()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artist not found"));
            //create a for loop for the set of product Id I am getting
            List<JewellerOrderDesignRequest> desigReqs = jor.getDesignIds();
            List<ProductInfo> productDetails = null;
            List<PaymentsTable> productPayments = null;
            OrderTable order = new OrderTable();

            desigReqs.forEach((designReq) -> {
                        DesignInfo design = designRepository.findById(UUID.fromString(designReq.getDesignId()))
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
                        payment.setPaymentStatus(PaymentStatus.PENDING); // Initially unpai// Initially token unpaid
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
                        singleProd.setOrderStatus(OrderStatus.ACCEPTED.name());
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
            order.setOrderStatus(OrderStatus.ACCEPTED);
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

    private boolean getIfOrdersArePaid(List<ProductInfo> prodInfo){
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
    private boolean getIfOrdersTokenPaid(List<ProductInfo> prodInfo){
        for (ProductInfo product : prodInfo) {
            if (!product.isTokenPaid()) {
                return false;
            }
        }
        return true;
    }

    public JewellersInfo getJewellerById(String jewellerId) {
        return jewellerRepository.findById(UUID.fromString(jewellerId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeweller not found"));
    }


    public List<GetOrderListByJewellerRes> getAllOrders(String jewellerId) {
        try {
            // Validate jeweller exists
            JewellersInfo jeweller = jewellerRepository.findById(UUID.fromString(jewellerId))
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Jeweller not found with ID: " + jewellerId
                    ));

            // Get orders for the jeweller with optimized query
            List<OrderTable> orders = orderRepository.findOrderByJewellerId(UUID.fromString(jewellerId));

            if (orders.isEmpty()) {
                logger.info("No orders found for jeweller ID: {}", jewellerId);
                return List.of();
            }

            return orders.stream().map(this::mapToOrderResponse).collect(Collectors.toList());

        } catch (ResponseStatusException e) {
            logger.error("Request failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error getting orders for jeweller {}: {}", jewellerId, e.getMessage());
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error retrieving orders"
            );
        }
    }
    private GetOrderListByJewellerRes mapToOrderResponse(OrderTable order) {
        try {
            // Calculate financial totals
            FinancialSummary financialSummary = financialSummaryServices.calculateFinancialSummary(order);

            // Get latest payment info
            PaymentInfo latestPaymentInfo = paymentServices.getLatestPaymentInfo(order);

            // Create product summaries
            List<OrderProductSummaryDTO> productSummaries = createProductSummaries(order);

            return GetOrderListByJewellerRes.builder()
                    // Basic Order Information
                    .orderId(order.getId())
                    .orderNumber(utils.generateOrderNumber(order)) // e.g., "ORD-2025-001"
                    .orderStatus(order.getOrderStatus().name())
                    .orderStatusDisplay(utils.getDisplayStatus(order.getOrderStatus()))
                    .orderDate(order.getOrderDate())
                    .orderDateFormatted(utils.formatOrderDate(order.getOrderDate()))

                    // Artist Information
                    .artistId(order.getArtist() != null ? order.getArtist().getId() : null)
                    .artistName(order.getArtist() != null ? order.getArtist().getName() : "Unknown Artist")
                    .artistEmail(order.getArtist() != null ? order.getArtist().getEmail() : null)
                    .artistPhone(order.getArtist() != null ? order.getArtist().getPhoneNumber() : null)

                    // Payment Information
                    .latestPaymentId(latestPaymentInfo.getPaymentId())
                    .paymentStatus(latestPaymentInfo.getPaymentStatus())
                    .isTokenPaid(order.isTokenPaid())
                    .isFullyPaid(order.isPaid())

                    // Financial Details
                    .totalAmount(financialSummary.getTotalAmount())
                    .paidAmount(financialSummary.getPaidAmount())
                    .pendingAmount(financialSummary.getPendingAmount())
                    .tokenAmount(financialSummary.getTokenAmount())
                    .serviceCharges(financialSummary.getServiceCharges())
                    .deliveryCharges(financialSummary.getDeliveryCharges())
                    .tax(financialSummary.getTax())
                    .formattedTotalAmount(utils.formatCurrency(financialSummary.getTotalAmount()))

                    // Order Summary
                    .totalProducts(order.getProducts() != null ? order.getProducts().size() : 0)
                    .productSummary(productSummaries)

                    // Fulfillment Status
                    .isFulfilled("FULFILLED".equals(order.getIsFulfilled()))
                    .fulfillmentStatus(utils.determineFulfillmentStatus(order))

                    // Additional Info
                    .priority(utils.determinePriority(order))
                    .estimatedDeliveryDate(utils.calculateEstimatedDelivery(order))
                    .hasActiveIssues(utils.checkForActiveIssues(order))
                    .lastUpdateStatus(utils.getLastUpdateStatus(order))
                    .lastUpdateDate(utils.getLastUpdateDate(order))
                    .build();

        } catch (Exception e) {
            logger.error("Error mapping order {}: {}", order.getId(), e.getMessage());
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error processing order: " + order.getId()
            );
        }
    }





    //    public List<GetOrderListByJewellerRes> getAllOrders(String jewellerId) {
//        try {
//            // Validate jeweller exists
//            JewellersInfo jeweller = jewellerRepository.findById(UUID.fromString(jewellerId))
//                    .orElseThrow(() -> new ResponseStatusException(
//                            HttpStatus.NOT_FOUND,
//                            "Jeweller not found with ID: " + jewellerId
//                    ));
//
//            // Get orders for the jeweller
//            List<OrderTable> orders = orderRepository.findOrderByJewellerId(UUID.fromString(jewellerId));
//
//            if (orders.isEmpty()) {
//                logger.info("No orders found for jeweller ID: {}", jewellerId);
//                return List.of();
//            }
//
//            return orders.stream().map(order -> {
//                try {
//                    GetOrderListByJewellerRes response = new GetOrderListByJewellerRes();
//                    response.setOrderId(order.getId().toString());
//                    response.setOrderStatus(order.getOrderStatus().name());
//                    response.setOrderDate(order.getOrderDate() != null ?
//                            order.getOrderDate().toString() : null);
//                    response.setTokenPaid(order.isTokenPaid());
//                    response.setArtistName(order.getArtist() != null ?
//                            order.getArtist().getName() : "Unknown Artist");
//                    logger.info("Processing order for artist: {}",
//                            order.getArtist() != null ? order.getArtist().getName() : "Unknown Artist"
//                    );
//
//                    // Initialize totals
//                    BigDecimal totalAmount = BigDecimal.ZERO;
//                    BigDecimal totalTax = BigDecimal.ZERO;
//                    BigDecimal totalServiceCharges = BigDecimal.ZERO;
//                    BigDecimal totalDeliveryCharges = BigDecimal.ZERO;
//
//                    // Process payments if they exist
//                    if (order.getPaymentSet() != null && !order.getPaymentSet().isEmpty()) {
//                        PaymentsTable latestPayment = order.getPaymentSet()
//                                .get(order.getPaymentSet().size() - 1);
//
//                        response.setPaymentId(latestPayment.getId().toString());
//                        response.setPaymentStatus(latestPayment.getPaymentStatus().name());
//                        response.setTokenAmount(latestPayment.getTokenAmount());
//
//                        // Sum all payment amounts
//                        for (PaymentsTable payment : order.getPaymentSet()) {
//                            totalAmount = totalAmount.add(
//                                    payment.getTotalAmount() != null ?
//                                            payment.getTotalAmount() : BigDecimal.ZERO
//                            );
//                            totalTax = totalTax.add(
//                                    payment.getTax() != null ?
//                                            payment.getTax() : BigDecimal.ZERO
//                            );
//                            totalServiceCharges = totalServiceCharges.add(
//                                    payment.getServiceCharges() != null ?
//                                            payment.getServiceCharges() : BigDecimal.ZERO
//                            );
//                            totalDeliveryCharges = totalDeliveryCharges.add(
//                                    payment.getDeliveryCharges() != null ?
//                                            payment.getDeliveryCharges() : BigDecimal.ZERO
//                            );
//                        }
//                    }
//
//                    response.setTotalAmount(totalAmount);
//                    response.setTax(totalTax);
//                    response.setServiceCharges(totalServiceCharges);
//                    response.setDeliveryCharges(totalDeliveryCharges);
//
//                    return response;
//                } catch (Exception e) {
//                    logger.error("Error processing order {}: {}",
//                            order.getId(), e.getMessage());
//                    throw new ResponseStatusException(
//                            HttpStatus.INTERNAL_SERVER_ERROR,
//                            "Error processing order: " + order.getId()
//                    );
//                }
//            }).collect(Collectors.toList());
//
//        } catch (ResponseStatusException e) {
//            logger.error("Request failed: {}", e.getMessage());
//            throw e;
//        } catch (Exception e) {
//            logger.error("Unexpected error: {}", e.getMessage());
//            throw new ResponseStatusException(
//                    HttpStatus.INTERNAL_SERVER_ERROR,
//                    "Error retrieving orders"
//            );
//        }
//    }
    @Transactional
    public void assignWalletToJeweller(JewellersInfo jeweller) {
        logger.info("Assigning wallet to jeweller: {}", jeweller.getId());
        try {
            JewellerWallet wallet = walletService.createWallet(jeweller.getId().toString());
            logger.info("Successfully created wallet {} for jeweller {}",
                    wallet.getId(), jeweller.getId());
        } catch (ResponseStatusException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                logger.warn("Wallet already exists for jeweller: {}", jeweller.getId());
                return;
            }
            logger.error("Failed to create wallet for jeweller {}: {}",
                    jeweller.getId(), e.getMessage());
            throw e;
        }
    }

    public List<JewellersInfo> getAllJewellers() {
        // Fetch all jewellers from the repository
        return jewellerRepository.findAll();

        // Map each JewellersInfo entity to JewellerInfoResponseDTO

    }


    private List<OrderProductSummaryDTO> createProductSummaries(OrderTable order) {
        if (order.getProducts() == null) {
            return List.of();
        }

        return order.getProducts().stream()
                .map(product -> OrderProductSummaryDTO.builder()
                        .productId(product.getId())
                        .designName(product.getDesign() != null ? product.getDesign().getDesignName() : "Unknown Design")
                        .designCategory(product.getDesign() != null ? product.getDesign().getDesignCategory() : null)
                        .primaryImageUrl(utils.getPrimaryImageUrl(product.getDesign()))
                        .productPrice(product.getDesign() != null ? product.getDesign().getPrice() : BigDecimal.ZERO)
                        .isCustomDesign(product.getDesign() != null ? product.getDesign().isCustom() : false)
                        .productStatus(product.getOrderStatus())
                        .isProductFulfilled(product.isFulfilledSingle())
                        .build())
                .collect(Collectors.toList());
    }

    public JewellerInfoDTO buildJewellerInfo(JewellersInfo jeweller) {
        if (jeweller == null) {
            return null;
        }

        return JewellerInfoDTO.builder()
                .jewellerId(jeweller.getId())
                .businessName(jeweller.getName())
                .contactName(jeweller.getName())
                .email(jeweller.getEmail())
                .phone(jeweller.getPhoneNumber())
                .address(jeweller.getAddress())
//                .city(jeweller.())
//                .state(jeweller.getState())
//                .pincode(jeweller.getPincode())
                .build();
    }



}
