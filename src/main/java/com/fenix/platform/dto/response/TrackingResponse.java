package com.fenix.platform.dto.response;

import com.fenix.platform.enums.TrackingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Tracking.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackingResponse {
    private UUID id;
    private UUID fulfillmentId;
    private String trackingNumber;
    private String carrier;
    private String trackingUrl;
    private TrackingStatus status;
    private Boolean isPrimary;
    private LocalDateTime lastEventAt;
    private Instant createdAt;
    private Instant updatedAt;
}
