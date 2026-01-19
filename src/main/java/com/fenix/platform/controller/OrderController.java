package com.fenix.platform.controller;

import com.fenix.platform.dto.request.OrderCreateRequest;
import com.fenix.platform.dto.request.OrderPatchRequest;
import com.fenix.platform.dto.request.OrderUpdateRequest;
import com.fenix.platform.dto.response.OrderResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import com.fenix.platform.service.OrderService;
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
 * REST controller for Order operations.
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management APIs")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create (or upsert) order")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {
        log.info("REST request to create order with externalOrderId: {}", request.getExternalOrderId());
        OrderResponse response = orderService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Search orders (date range + pagination)")
    public ResponseEntity<PagedResponse<OrderResponse>> searchOrders(
            @Parameter(description = "Organization ID", required = true)
            @RequestParam UUID orgId,
            @Parameter(description = "Website ID (optional)")
            @RequestParam(required = false) UUID websiteId,
            @Parameter(description = "Filter by status")
            @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Filter by financial status")
            @RequestParam(required = false) FinancialStatus financialStatus,
            @Parameter(description = "Filter by fulfillment status")
            @RequestParam(required = false) FulfillmentOverallStatus fulfillmentStatus,
            @Parameter(description = "Start datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "ingestedAt,desc") String sort) {
        
        log.debug("REST request to search orders for org: {}", orgId);
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<OrderResponse> response = orderService.search(
                orgId, websiteId, status, financialStatus, fulfillmentStatus, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search order by external order id/number")
    public ResponseEntity<PagedResponse<OrderResponse>> searchOrderByExternal(
            @Parameter(description = "Organization ID", required = true)
            @RequestParam UUID orgId,
            @Parameter(description = "Website ID (optional)")
            @RequestParam(required = false) UUID websiteId,
            @Parameter(description = "External order ID")
            @RequestParam(required = false) String externalOrderId,
            @Parameter(description = "External order number")
            @RequestParam(required = false) String externalOrderNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.debug("REST request to search orders by external ID/number for org: {}", orgId);
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<OrderResponse> response = orderService.searchByExternal(
                orgId, websiteId, externalOrderId, externalOrderNumber, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by id")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable UUID orderId) {
        log.debug("REST request to get order: {}", orderId);
        OrderResponse response = orderService.getById(orderId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{orderId}")
    @Operation(summary = "Update order (full replace)")
    public ResponseEntity<OrderResponse> updateOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody OrderUpdateRequest request) {
        log.info("REST request to update order: {}", orderId);
        OrderResponse response = orderService.update(orderId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{orderId}")
    @Operation(summary = "Update order (partial)")
    public ResponseEntity<OrderResponse> patchOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody OrderPatchRequest request) {
        log.info("REST request to patch order: {}", orderId);
        OrderResponse response = orderService.patch(orderId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "Delete order")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID orderId) {
        log.info("REST request to delete order: {}", orderId);
        orderService.delete(orderId);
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
