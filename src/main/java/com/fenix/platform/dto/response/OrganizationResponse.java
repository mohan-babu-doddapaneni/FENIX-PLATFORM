package com.fenix.platform.dto.response;

import com.fenix.platform.enums.OrgStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for Organization (Tenant).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationResponse {
    private UUID id;
    private String externalId;
    private String name;
    private OrgStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
