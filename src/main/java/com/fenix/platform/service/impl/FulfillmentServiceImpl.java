package com.fenix.platform.service.impl;

import com.fenix.platform.dto.request.FulfillmentCreateRequest;
import com.fenix.platform.dto.request.FulfillmentPatchRequest;
import com.fenix.platform.dto.request.FulfillmentUpdateRequest;
import com.fenix.platform.dto.response.FulfillmentResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.entity.Fulfillment;
import com.fenix.platform.entity.Order;
import com.fenix.platform.enums.FulfillmentStatus;
import com.fenix.platform.exception.DuplicateResourceException;
import com.fenix.platform.exception.ResourceNotFoundException;
import com.fenix.platform.mapper.FulfillmentMapper;
import com.fenix.platform.repository.FulfillmentRepository;
import com.fenix.platform.repository.OrderRepository;
import com.fenix.platform.service.FulfillmentService;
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
 * Implementation of FulfillmentService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FulfillmentServiceImpl implements FulfillmentService {

    private final FulfillmentRepository fulfillmentRepository;
    private final OrderRepository orderRepository;
    private final FulfillmentMapper fulfillmentMapper;

    @Override
    @Transactional
    public FulfillmentResponse create(UUID orderId, FulfillmentCreateRequest request) {
        log.info("Creating fulfillment with externalFulfillmentId: {} for order: {}", 
                 request.getExternalFulfillmentId(), orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        // Check for duplicate fulfillment
        if (fulfillmentRepository.existsByTenantIdAndOrderIdAndExternalFulfillmentId(
                order.getTenant().getId(), orderId, request.getExternalFulfillmentId())) {
            throw new DuplicateResourceException("Fulfillment", "externalFulfillmentId", 
                                                  request.getExternalFulfillmentId());
        }
        
        Fulfillment fulfillment = fulfillmentMapper.toEntity(request);
        fulfillment.setOrder(order);
        fulfillment.setTenant(order.getTenant());
        fulfillment = fulfillmentRepository.save(fulfillment);
        
        log.info("Created fulfillment with ID: {}", fulfillment.getId());
        return fulfillmentMapper.toResponse(fulfillment);
    }

    @Override
    public FulfillmentResponse getById(UUID orderId, UUID fulfillmentId) {
        log.debug("Getting fulfillment by ID: {} for order: {}", fulfillmentId, orderId);
        
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        Fulfillment fulfillment = fulfillmentRepository.findByIdAndOrderId(fulfillmentId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
        
        return fulfillmentMapper.toResponse(fulfillment);
    }

    @Override
    @Transactional
    public FulfillmentResponse update(UUID orderId, UUID fulfillmentId, FulfillmentUpdateRequest request) {
        log.info("Updating fulfillment with ID: {} for order: {}", fulfillmentId, orderId);
        
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        Fulfillment fulfillment = fulfillmentRepository.findByIdAndOrderId(fulfillmentId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
        
        // Check for duplicate externalFulfillmentId if changed
        if (!fulfillment.getExternalFulfillmentId().equals(request.getExternalFulfillmentId())) {
            if (fulfillmentRepository.existsByTenantIdAndOrderIdAndExternalFulfillmentId(
                    fulfillment.getTenant().getId(), orderId, request.getExternalFulfillmentId())) {
                throw new DuplicateResourceException("Fulfillment", "externalFulfillmentId", 
                                                      request.getExternalFulfillmentId());
            }
        }
        
        fulfillmentMapper.updateEntity(fulfillment, request);
        fulfillment = fulfillmentRepository.save(fulfillment);
        
        log.info("Updated fulfillment with ID: {}", fulfillmentId);
        return fulfillmentMapper.toResponse(fulfillment);
    }

    @Override
    @Transactional
    public FulfillmentResponse patch(UUID orderId, UUID fulfillmentId, FulfillmentPatchRequest request) {
        log.info("Patching fulfillment with ID: {} for order: {}", fulfillmentId, orderId);
        
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        Fulfillment fulfillment = fulfillmentRepository.findByIdAndOrderId(fulfillmentId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
        
        fulfillmentMapper.patchEntity(fulfillment, request);
        fulfillment = fulfillmentRepository.save(fulfillment);
        
        log.info("Patched fulfillment with ID: {}", fulfillmentId);
        return fulfillmentMapper.toResponse(fulfillment);
    }

    @Override
    @Transactional
    public void delete(UUID orderId, UUID fulfillmentId) {
        log.info("Deleting fulfillment with ID: {} for order: {}", fulfillmentId, orderId);
        
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        Fulfillment fulfillment = fulfillmentRepository.findByIdAndOrderId(fulfillmentId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
        
        fulfillmentRepository.delete(fulfillment);
        log.info("Deleted fulfillment with ID: {}", fulfillmentId);
    }

    @Override
    public PagedResponse<FulfillmentResponse> list(
            UUID orderId,
            FulfillmentStatus status,
            String carrier,
            Instant from,
            Instant to,
            Pageable pageable) {
        
        log.debug("Listing fulfillments for order: {} with filters", orderId);
        
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        Page<Fulfillment> page = fulfillmentRepository.findByOrderWithFilters(
                orderId, status, carrier, from, to, pageable);
        
        List<FulfillmentResponse> responses = page.getContent().stream()
                .map(fulfillmentMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PagedResponse<FulfillmentResponse> searchByExternal(
            UUID orderId,
            String externalFulfillmentId,
            Pageable pageable) {
        
        log.debug("Searching fulfillments by externalFulfillmentId: {} for order: {}", 
                  externalFulfillmentId, orderId);
        
        // Verify order exists
        if (!orderRepository.existsById(orderId)) {
            throw new ResourceNotFoundException("Order", "id", orderId);
        }
        
        Page<Fulfillment> page = fulfillmentRepository.searchByExternal(orderId, externalFulfillmentId, pageable);
        
        List<FulfillmentResponse> responses = page.getContent().stream()
                .map(fulfillmentMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
