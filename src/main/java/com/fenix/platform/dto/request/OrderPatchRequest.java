package com.fenix.platform.dto.request;

import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request DTO for partially updating an Order.
 * All fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPatchRequest {
    
    @Size(max = 128, message = "External order number must not exceed 128 characters")
    private String externalOrderNumber;
    
    private OrderStatus status;
    
    private FinancialStatus financialStatus;
    
    private FulfillmentOverallStatus fulfillmentStatus;
    
    @Email(message = "Customer email must be a valid email address")
    @Size(max = 320, message = "Customer email must not exceed 320 characters")
    private String customerEmail;
    
    @DecimalMin(value = "0.0", inclusive = true, message = "Order total must be non-negative")
    private BigDecimal orderTotal;
    
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a valid 3-letter ISO currency code")
    private String currency;
    
    private LocalDateTime orderCreatedAt;
    
    private LocalDateTime orderUpdatedAt;
}
