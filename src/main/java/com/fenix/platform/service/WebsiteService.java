package com.fenix.platform.service;

import com.fenix.platform.dto.request.WebsiteCreateRequest;
import com.fenix.platform.dto.request.WebsitePatchRequest;
import com.fenix.platform.dto.request.WebsiteUpdateRequest;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.dto.response.WebsiteResponse;
import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

/**
 * Service interface for Website operations.
 */
public interface WebsiteService {

    WebsiteResponse create(UUID orgId, WebsiteCreateRequest request);

    WebsiteResponse getById(UUID orgId, UUID websiteId);

    WebsiteResponse update(UUID orgId, UUID websiteId, WebsiteUpdateRequest request);

    WebsiteResponse patch(UUID orgId, UUID websiteId, WebsitePatchRequest request);

    void delete(UUID orgId, UUID websiteId);

    PagedResponse<WebsiteResponse> list(
            UUID orgId,
            WebsiteStatus status,
            Platform platform,
            String code,
            String domain,
            Instant from,
            Instant to,
            Pageable pageable);

    PagedResponse<WebsiteResponse> search(
            UUID orgId,
            UUID websiteId,
            String code,
            String domain,
            Pageable pageable);
}
