package com.fenix.platform.dto.response;

import com.fenix.platform.enums.FulfillmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Fulfillment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FulfillmentResponse {
    private UUID id;
    private UUID orderId;
    private String externalFulfillmentId;
    private FulfillmentStatus status;
    private String carrier;
    private String serviceLevel;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private Instant createdAt;
    private Instant updatedAt;
}
