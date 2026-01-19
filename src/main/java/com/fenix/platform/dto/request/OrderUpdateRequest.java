package com.fenix.platform.dto.request;

import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Request DTO for fully updating an Order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderUpdateRequest {
    
    @NotNull(message = "Organization ID is required")
    private UUID orgId;
    
    @NotNull(message = "Website ID is required")
    private UUID websiteId;
    
    @NotBlank(message = "External order ID is required")
    @Size(max = 128, message = "External order ID must not exceed 128 characters")
    private String externalOrderId;
    
    @Size(max = 128, message = "External order number must not exceed 128 characters")
    private String externalOrderNumber;
    
    @NotNull(message = "Status is required for full update")
    private OrderStatus status;
    
    @NotNull(message = "Financial status is required for full update")
    private FinancialStatus financialStatus;
    
    @NotNull(message = "Fulfillment status is required for full update")
    private FulfillmentOverallStatus fulfillmentStatus;
    
    @Email(message = "Customer email must be a valid email address")
    @Size(max = 320, message = "Customer email must not exceed 320 characters")
    private String customerEmail;
    
    @NotNull(message = "Order total is required for full update")
    @DecimalMin(value = "0.0", inclusive = true, message = "Order total must be non-negative")
    private BigDecimal orderTotal;
    
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a valid 3-letter ISO currency code")
    private String currency;
    
    private LocalDateTime orderCreatedAt;
    
    private LocalDateTime orderUpdatedAt;
}
