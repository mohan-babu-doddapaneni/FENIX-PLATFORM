package com.fenix.platform.dto.request;

import com.fenix.platform.enums.TrackingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Request DTO for fully updating Tracking.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackingUpdateRequest {
    
    @NotBlank(message = "Tracking number is required")
    @Size(max = 128, message = "Tracking number must not exceed 128 characters")
    private String trackingNumber;
    
    @Size(max = 64, message = "Carrier must not exceed 64 characters")
    private String carrier;
    
    @Size(max = 1024, message = "Tracking URL must not exceed 1024 characters")
    private String trackingUrl;
    
    @NotNull(message = "Status is required for full update")
    private TrackingStatus status;
    
    @NotNull(message = "isPrimary is required for full update")
    private Boolean isPrimary;
    
    private LocalDateTime lastEventAt;
}
