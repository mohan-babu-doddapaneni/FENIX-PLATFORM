package com.fenix.platform.dto.request;

import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for fully updating a Website.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteUpdateRequest {
    
    @NotBlank(message = "Website code is required")
    @Size(min = 2, max = 100, message = "Website code must be between 2 and 100 characters")
    private String code;
    
    @NotBlank(message = "Website name is required")
    @Size(min = 2, max = 255, message = "Website name must be between 2 and 255 characters")
    private String name;
    
    @NotNull(message = "Platform is required")
    private Platform platform;
    
    private String domain;
    
    @NotNull(message = "Status is required for full update")
    private WebsiteStatus status;
}
