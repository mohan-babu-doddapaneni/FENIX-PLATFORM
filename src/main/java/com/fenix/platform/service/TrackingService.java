package com.fenix.platform.service;

import com.fenix.platform.dto.request.TrackingCreateRequest;
import com.fenix.platform.dto.request.TrackingPatchRequest;
import com.fenix.platform.dto.request.TrackingUpdateRequest;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.dto.response.TrackingResponse;
import com.fenix.platform.enums.TrackingStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

/**
 * Service interface for Tracking operations.
 */
public interface TrackingService {

    TrackingResponse create(UUID fulfillmentId, TrackingCreateRequest request);

    TrackingResponse getById(UUID fulfillmentId, UUID trackingId);

    TrackingResponse update(UUID fulfillmentId, UUID trackingId, TrackingUpdateRequest request);

    TrackingResponse patch(UUID fulfillmentId, UUID trackingId, TrackingPatchRequest request);

    void delete(UUID fulfillmentId, UUID trackingId);

    PagedResponse<TrackingResponse> list(
            UUID fulfillmentId,
            TrackingStatus status,
            String carrier,
            String trackingNumber,
            Instant from,
            Instant to,
            Pageable pageable);

    PagedResponse<TrackingResponse> searchByNumber(
            UUID fulfillmentId,
            String trackingNumber,
            String carrier,
            Pageable pageable);
}
