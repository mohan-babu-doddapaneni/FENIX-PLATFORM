package com.fenix.platform.dto.request;

import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for partially updating a Website.
 * All fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsitePatchRequest {
    
    @Size(min = 2, max = 100, message = "Website code must be between 2 and 100 characters")
    private String code;
    
    @Size(min = 2, max = 255, message = "Website name must be between 2 and 255 characters")
    private String name;
    
    private Platform platform;
    
    private String domain;
    
    private WebsiteStatus status;
}
