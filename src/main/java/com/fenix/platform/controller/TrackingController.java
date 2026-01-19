package com.fenix.platform.controller;

import com.fenix.platform.dto.request.TrackingCreateRequest;
import com.fenix.platform.dto.request.TrackingPatchRequest;
import com.fenix.platform.dto.request.TrackingUpdateRequest;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.dto.response.TrackingResponse;
import com.fenix.platform.enums.TrackingStatus;
import com.fenix.platform.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

/**
 * REST controller for Tracking operations.
 */
@Slf4j
@RestController
@RequestMapping("/fulfillments/{fulfillmentId}/tracking")
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Tracking management APIs")
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping
    @Operation(summary = "Create tracking for a fulfillment")
    public ResponseEntity<TrackingResponse> createTracking(
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody TrackingCreateRequest request) {
        log.info("REST request to create tracking for fulfillment: {}", fulfillmentId);
        TrackingResponse response = trackingService.create(fulfillmentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search tracking for a fulfillment (date range + pagination)")
    public ResponseEntity<PagedResponse<TrackingResponse>> listTracking(
            @PathVariable UUID fulfillmentId,
            @Parameter(description = "Filter by status")
            @RequestParam(required = false) TrackingStatus status,
            @Parameter(description = "Filter by carrier")
            @RequestParam(required = false) String carrier,
            @Parameter(description = "Filter by tracking number")
            @RequestParam(required = false) String trackingNumber,
            @Parameter(description = "Start datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        log.debug("REST request to list tracking for fulfillment: {}", fulfillmentId);
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<TrackingResponse> response = trackingService.list(
                fulfillmentId, status, carrier, trackingNumber, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search tracking by trackingNumber (within fulfillment)")
    public ResponseEntity<PagedResponse<TrackingResponse>> searchTracking(
            @PathVariable UUID fulfillmentId,
            @Parameter(description = "Tracking number", required = true)
            @RequestParam String trackingNumber,
            @Parameter(description = "Carrier (optional)")
            @RequestParam(required = false) String carrier,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.debug("REST request to search tracking by number for fulfillment: {}", fulfillmentId);
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<TrackingResponse> response = trackingService.searchByNumber(
                fulfillmentId, trackingNumber, carrier, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{trackingId}")
    @Operation(summary = "Get tracking by id")
    public ResponseEntity<TrackingResponse> getTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        log.debug("REST request to get tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        TrackingResponse response = trackingService.getById(fulfillmentId, trackingId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{trackingId}")
    @Operation(summary = "Update tracking (full replace)")
    public ResponseEntity<TrackingResponse> updateTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingUpdateRequest request) {
        log.info("REST request to update tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        TrackingResponse response = trackingService.update(fulfillmentId, trackingId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{trackingId}")
    @Operation(summary = "Update tracking (partial)")
    public ResponseEntity<TrackingResponse> patchTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingPatchRequest request) {
        log.info("REST request to patch tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        TrackingResponse response = trackingService.patch(fulfillmentId, trackingId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{trackingId}")
    @Operation(summary = "Delete tracking")
    public ResponseEntity<Void> deleteTracking(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        log.info("REST request to delete tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        trackingService.delete(fulfillmentId, trackingId);
        return ResponseEntity.noContent().build();
    }

    private Pageable createPageable(int page, int size, String sort) {
        size = Math.min(Math.max(size, 1), 500);
        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortField));
    }
}
