package com.example.Kubera.dto.responses;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderProductSummaryDTO {
    private UUID productId;
    private String designName;
    private String designCategory;
    private String primaryImageUrl;
    private BigDecimal productPrice;
    private boolean isCustomDesign;
    private String productStatus;
    private boolean isProductFulfilled;
}
