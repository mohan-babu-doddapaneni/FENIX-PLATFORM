package com.fenix.platform.controller;

import com.fenix.platform.dto.request.FulfillmentCreateRequest;
import com.fenix.platform.dto.request.FulfillmentPatchRequest;
import com.fenix.platform.dto.request.FulfillmentUpdateRequest;
import com.fenix.platform.dto.response.FulfillmentResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.FulfillmentStatus;
import com.fenix.platform.service.FulfillmentService;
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
 * REST controller for Fulfillment operations.
 */
@Slf4j
@RestController
@RequestMapping("/orders/{orderId}/fulfillments")
@RequiredArgsConstructor
@Tag(name = "Fulfillments", description = "Fulfillment management APIs")
public class FulfillmentController {

    private final FulfillmentService fulfillmentService;

    @PostMapping
    @Operation(summary = "Create fulfillment for an order")
    public ResponseEntity<FulfillmentResponse> createFulfillment(
            @PathVariable UUID orderId,
            @Valid @RequestBody FulfillmentCreateRequest request) {
        log.info("REST request to create fulfillment for order: {}", orderId);
        FulfillmentResponse response = fulfillmentService.create(orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search fulfillments for an order (date range + pagination)")
    public ResponseEntity<PagedResponse<FulfillmentResponse>> listFulfillments(
            @PathVariable UUID orderId,
            @Parameter(description = "Filter by status")
            @RequestParam(required = false) FulfillmentStatus status,
            @Parameter(description = "Filter by carrier (contains)")
            @RequestParam(required = false) String carrier,
            @Parameter(description = "Start datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        log.debug("REST request to list fulfillments for order: {}", orderId);
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<FulfillmentResponse> response = fulfillmentService.list(
                orderId, status, carrier, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search fulfillment by external fulfillment id")
    public ResponseEntity<PagedResponse<FulfillmentResponse>> searchFulfillments(
            @PathVariable UUID orderId,
            @Parameter(description = "External fulfillment ID", required = true)
            @RequestParam String externalFulfillmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.debug("REST request to search fulfillments by external ID for order: {}", orderId);
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<FulfillmentResponse> response = fulfillmentService.searchByExternal(
                orderId, externalFulfillmentId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{fulfillmentId}")
    @Operation(summary = "Get fulfillment by id")
    public ResponseEntity<FulfillmentResponse> getFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId) {
        log.debug("REST request to get fulfillment: {} for order: {}", fulfillmentId, orderId);
        FulfillmentResponse response = fulfillmentService.getById(orderId, fulfillmentId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{fulfillmentId}")
    @Operation(summary = "Update fulfillment (full replace)")
    public ResponseEntity<FulfillmentResponse> updateFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody FulfillmentUpdateRequest request) {
        log.info("REST request to update fulfillment: {} for order: {}", fulfillmentId, orderId);
        FulfillmentResponse response = fulfillmentService.update(orderId, fulfillmentId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{fulfillmentId}")
    @Operation(summary = "Update fulfillment (partial)")
    public ResponseEntity<FulfillmentResponse> patchFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody FulfillmentPatchRequest request) {
        log.info("REST request to patch fulfillment: {} for order: {}", fulfillmentId, orderId);
        FulfillmentResponse response = fulfillmentService.patch(orderId, fulfillmentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{fulfillmentId}")
    @Operation(summary = "Delete fulfillment")
    public ResponseEntity<Void> deleteFulfillment(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId) {
        log.info("REST request to delete fulfillment: {} for order: {}", fulfillmentId, orderId);
        fulfillmentService.delete(orderId, fulfillmentId);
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
