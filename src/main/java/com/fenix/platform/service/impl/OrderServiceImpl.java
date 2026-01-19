package com.fenix.platform.service.impl;

import com.fenix.platform.dto.request.OrderCreateRequest;
import com.fenix.platform.dto.request.OrderPatchRequest;
import com.fenix.platform.dto.request.OrderUpdateRequest;
import com.fenix.platform.dto.response.OrderResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.entity.Order;
import com.fenix.platform.entity.Store;
import com.fenix.platform.entity.Tenant;
import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import com.fenix.platform.exception.BadRequestException;
import com.fenix.platform.exception.DuplicateResourceException;
import com.fenix.platform.exception.ResourceNotFoundException;
import com.fenix.platform.mapper.OrderMapper;
import com.fenix.platform.repository.OrderRepository;
import com.fenix.platform.repository.StoreRepository;
import com.fenix.platform.repository.TenantRepository;
import com.fenix.platform.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of OrderService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final TenantRepository tenantRepository;
    private final StoreRepository storeRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse create(OrderCreateRequest request) {
        log.info("Creating order with externalOrderId: {} for org: {}, website: {}", 
                 request.getExternalOrderId(), request.getOrgId(), request.getWebsiteId());
        
        // Validate organization exists
        Tenant tenant = tenantRepository.findById(request.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", request.getOrgId()));
        
        // Validate website exists and belongs to organization
        Store store = storeRepository.findByIdAndTenantId(request.getWebsiteId(), request.getOrgId())
                .orElseThrow(() -> new BadRequestException(
                        String.format("Website %s not found or does not belong to organization %s", 
                                      request.getWebsiteId(), request.getOrgId())));
        
        // Check for duplicate order
        if (orderRepository.existsByTenantIdAndStoreIdAndExternalOrderId(
                request.getOrgId(), request.getWebsiteId(), request.getExternalOrderId())) {
            throw new DuplicateResourceException("Order", "externalOrderId", request.getExternalOrderId());
        }
        
        Order order = orderMapper.toEntity(request);
        order.setTenant(tenant);
        order.setStore(store);
        order = orderRepository.save(order);
        
        log.info("Created order with ID: {}", order.getId());
        return orderMapper.toResponse(order);
    }

    @Override
    public OrderResponse getById(UUID orderId) {
        log.debug("Getting order by ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse update(UUID orderId, OrderUpdateRequest request) {
        log.info("Updating order with ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        // Validate organization and website if changed
        if (!order.getTenant().getId().equals(request.getOrgId())) {
            Tenant tenant = tenantRepository.findById(request.getOrgId())
                    .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", request.getOrgId()));
            order.setTenant(tenant);
        }
        
        if (!order.getStore().getId().equals(request.getWebsiteId())) {
            Store store = storeRepository.findByIdAndTenantId(request.getWebsiteId(), request.getOrgId())
                    .orElseThrow(() -> new BadRequestException(
                            String.format("Website %s not found or does not belong to organization %s", 
                                          request.getWebsiteId(), request.getOrgId())));
            order.setStore(store);
        }
        
        // Check for duplicate externalOrderId if changed
        if (!order.getExternalOrderId().equals(request.getExternalOrderId())) {
            if (orderRepository.existsByTenantIdAndStoreIdAndExternalOrderId(
                    request.getOrgId(), request.getWebsiteId(), request.getExternalOrderId())) {
                throw new DuplicateResourceException("Order", "externalOrderId", request.getExternalOrderId());
            }
        }
        
        orderMapper.updateEntity(order, request);
        order = orderRepository.save(order);
        
        log.info("Updated order with ID: {}", orderId);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse patch(UUID orderId, OrderPatchRequest request) {
        log.info("Patching order with ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        orderMapper.patchEntity(order, request);
        order = orderRepository.save(order);
        
        log.info("Patched order with ID: {}", orderId);
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public void delete(UUID orderId) {
        log.info("Deleting order with ID: {}", orderId);
        
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        orderRepository.deleteById(orderId);
        log.info("Deleted order with ID: {}", orderId);
    }

    @Override
    public PagedResponse<OrderResponse> search(
            UUID orgId,
            UUID websiteId,
            OrderStatus status,
            FinancialStatus financialStatus,
            FulfillmentOverallStatus fulfillmentStatus,
            Instant from,
            Instant to,
            Pageable pageable) {
        
        log.debug("Searching orders for org: {} with filters", orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Page<Order> page = orderRepository.findWithFilters(
                orgId, websiteId, status, financialStatus, fulfillmentStatus, from, to, pageable);
        
        List<OrderResponse> responses = page.getContent().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PagedResponse<OrderResponse> searchByExternal(
            UUID orgId,
            UUID websiteId,
            String externalOrderId,
            String externalOrderNumber,
            Pageable pageable) {
        
        log.debug("Searching orders by external ID/number for org: {}", orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Page<Order> page = orderRepository.searchByExternal(
                orgId, websiteId, externalOrderId, externalOrderNumber, pageable);
        
        List<OrderResponse> responses = page.getContent().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
