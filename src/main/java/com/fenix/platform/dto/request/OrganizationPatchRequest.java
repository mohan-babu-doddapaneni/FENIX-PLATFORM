package com.fenix.platform.dto.request;

import com.fenix.platform.enums.OrgStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for partially updating an Organization.
 * All fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationPatchRequest {
    
    private String externalId;
    
    @Size(min = 2, max = 255, message = "Organization name must be between 2 and 255 characters")
    private String name;
    
    private OrgStatus status;
}
