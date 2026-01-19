package com.fenix.platform.service;

import com.fenix.platform.dto.request.OrganizationCreateRequest;
import com.fenix.platform.dto.request.OrganizationPatchRequest;
import com.fenix.platform.dto.request.OrganizationUpdateRequest;
import com.fenix.platform.dto.response.OrganizationResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.OrgStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

/**
 * Service interface for Organization operations.
 */
public interface OrganizationService {

    OrganizationResponse create(OrganizationCreateRequest request);

    OrganizationResponse getById(UUID id);

    OrganizationResponse update(UUID id, OrganizationUpdateRequest request);

    OrganizationResponse patch(UUID id, OrganizationPatchRequest request);

    void delete(UUID id);

    PagedResponse<OrganizationResponse> list(
            OrgStatus status,
            String name,
            Instant from,
            Instant to,
            Pageable pageable);

    PagedResponse<OrganizationResponse> searchByExternalId(String externalId, Pageable pageable);
}
