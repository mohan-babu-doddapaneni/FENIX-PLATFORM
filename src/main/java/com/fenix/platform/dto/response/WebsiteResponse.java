package com.fenix.platform.dto.response;

import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for Website (Store).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteResponse {
    private UUID id;
    private UUID orgId;
    private String code;
    private String name;
    private Platform platform;
    private String domain;
    private WebsiteStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
