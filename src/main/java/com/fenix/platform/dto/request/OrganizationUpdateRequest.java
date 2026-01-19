package com.fenix.platform.dto.request;

import com.fenix.platform.enums.OrgStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for fully updating an Organization.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationUpdateRequest {
    
    private String externalId;
    
    @NotBlank(message = "Organization name is required")
    @Size(min = 2, max = 255, message = "Organization name must be between 2 and 255 characters")
    private String name;
    
    @NotNull(message = "Status is required for full update")
    private OrgStatus status;
}
