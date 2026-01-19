package com.fenix.platform.service;

import com.fenix.platform.dto.request.FulfillmentCreateRequest;
import com.fenix.platform.dto.request.FulfillmentPatchRequest;
import com.fenix.platform.dto.request.FulfillmentUpdateRequest;
import com.fenix.platform.dto.response.FulfillmentResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.FulfillmentStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

/**
 * Service interface for Fulfillment operations.
 */
public interface FulfillmentService {

    FulfillmentResponse create(UUID orderId, FulfillmentCreateRequest request);

    FulfillmentResponse getById(UUID orderId, UUID fulfillmentId);

    FulfillmentResponse update(UUID orderId, UUID fulfillmentId, FulfillmentUpdateRequest request);

    FulfillmentResponse patch(UUID orderId, UUID fulfillmentId, FulfillmentPatchRequest request);

    void delete(UUID orderId, UUID fulfillmentId);

    PagedResponse<FulfillmentResponse> list(
            UUID orderId,
            FulfillmentStatus status,
            String carrier,
            Instant from,
            Instant to,
            Pageable pageable);

    PagedResponse<FulfillmentResponse> searchByExternal(
            UUID orderId,
            String externalFulfillmentId,
            Pageable pageable);
}
