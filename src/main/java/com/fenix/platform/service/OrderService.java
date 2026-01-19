package com.fenix.platform.service;

import com.fenix.platform.dto.request.OrderCreateRequest;
import com.fenix.platform.dto.request.OrderPatchRequest;
import com.fenix.platform.dto.request.OrderUpdateRequest;
import com.fenix.platform.dto.response.OrderResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.UUID;

/**
 * Service interface for Order operations.
 */
public interface OrderService {

    OrderResponse create(OrderCreateRequest request);

    OrderResponse getById(UUID orderId);

    OrderResponse update(UUID orderId, OrderUpdateRequest request);

    OrderResponse patch(UUID orderId, OrderPatchRequest request);

    void delete(UUID orderId);

    PagedResponse<OrderResponse> search(
            UUID orgId,
            UUID websiteId,
            OrderStatus status,
            FinancialStatus financialStatus,
            FulfillmentOverallStatus fulfillmentStatus,
            Instant from,
            Instant to,
            Pageable pageable);

    PagedResponse<OrderResponse> searchByExternal(
            UUID orgId,
            UUID websiteId,
            String externalOrderId,
            String externalOrderNumber,
            Pageable pageable);
}
