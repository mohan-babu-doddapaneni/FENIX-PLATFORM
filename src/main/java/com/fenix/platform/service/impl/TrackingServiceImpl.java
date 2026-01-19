package com.fenix.platform.service.impl;

import com.fenix.platform.dto.request.TrackingCreateRequest;
import com.fenix.platform.dto.request.TrackingPatchRequest;
import com.fenix.platform.dto.request.TrackingUpdateRequest;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.dto.response.TrackingResponse;
import com.fenix.platform.entity.Fulfillment;
import com.fenix.platform.entity.Tracking;
import com.fenix.platform.enums.TrackingStatus;
import com.fenix.platform.exception.DuplicateResourceException;
import com.fenix.platform.exception.ResourceNotFoundException;
import com.fenix.platform.mapper.TrackingMapper;
import com.fenix.platform.repository.FulfillmentRepository;
import com.fenix.platform.repository.TrackingRepository;
import com.fenix.platform.service.TrackingService;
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
 * Implementation of TrackingService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrackingServiceImpl implements TrackingService {

    private final TrackingRepository trackingRepository;
    private final FulfillmentRepository fulfillmentRepository;
    private final TrackingMapper trackingMapper;

    @Override
    @Transactional
    public TrackingResponse create(UUID fulfillmentId, TrackingCreateRequest request) {
        log.info("Creating tracking with trackingNumber: {} for fulfillment: {}", 
                 request.getTrackingNumber(), fulfillmentId);
        
        Fulfillment fulfillment = fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
        
        // Check for duplicate tracking number within tenant
        if (trackingRepository.existsByTenantIdAndTrackingNumber(
                fulfillment.getTenant().getId(), request.getTrackingNumber())) {
            throw new DuplicateResourceException("Tracking", "trackingNumber", request.getTrackingNumber());
        }
        
        Tracking tracking = trackingMapper.toEntity(request);
        tracking.setFulfillment(fulfillment);
        tracking.setTenant(fulfillment.getTenant());
        tracking = trackingRepository.save(tracking);
        
        log.info("Created tracking with ID: {}", tracking.getId());
        return trackingMapper.toResponse(tracking);
    }

    @Override
    public TrackingResponse getById(UUID fulfillmentId, UUID trackingId) {
        log.debug("Getting tracking by ID: {} for fulfillment: {}", trackingId, fulfillmentId);
        
        // Verify fulfillment exists
        if (!fulfillmentRepository.existsById(fulfillmentId)) {
            throw new ResourceNotFoundException("Fulfillment", "id", fulfillmentId);
        }
        
        Tracking tracking = trackingRepository.findByIdAndFulfillmentId(trackingId, fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "id", trackingId));
        
        return trackingMapper.toResponse(tracking);
    }

    @Override
    @Transactional
    public TrackingResponse update(UUID fulfillmentId, UUID trackingId, TrackingUpdateRequest request) {
        log.info("Updating tracking with ID: {} for fulfillment: {}", trackingId, fulfillmentId);
        
        // Verify fulfillment exists
        if (!fulfillmentRepository.existsById(fulfillmentId)) {
            throw new ResourceNotFoundException("Fulfillment", "id", fulfillmentId);
        }
        
        Tracking tracking = trackingRepository.findByIdAndFulfillmentId(trackingId, fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "id", trackingId));
        
        // Check for duplicate tracking number if changed
        if (!tracking.getTrackingNumber().equals(request.getTrackingNumber())) {
            if (trackingRepository.existsByTenantIdAndTrackingNumber(
                    tracking.getTenant().getId(), request.getTrackingNumber())) {
                throw new DuplicateResourceException("Tracking", "trackingNumber", request.getTrackingNumber());
            }
        }
        
        trackingMapper.updateEntity(tracking, request);
        tracking = trackingRepository.save(tracking);
        
        log.info("Updated tracking with ID: {}", trackingId);
        return trackingMapper.toResponse(tracking);
    }

    @Override
    @Transactional
    public TrackingResponse patch(UUID fulfillmentId, UUID trackingId, TrackingPatchRequest request) {
        log.info("Patching tracking with ID: {} for fulfillment: {}", trackingId, fulfillmentId);
        
        // Verify fulfillment exists
        if (!fulfillmentRepository.existsById(fulfillmentId)) {
            throw new ResourceNotFoundException("Fulfillment", "id", fulfillmentId);
        }
        
        Tracking tracking = trackingRepository.findByIdAndFulfillmentId(trackingId, fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "id", trackingId));
        
        trackingMapper.patchEntity(tracking, request);
        tracking = trackingRepository.save(tracking);
        
        log.info("Patched tracking with ID: {}", trackingId);
        return trackingMapper.toResponse(tracking);
    }

    @Override
    @Transactional
    public void delete(UUID fulfillmentId, UUID trackingId) {
        log.info("Deleting tracking with ID: {} for fulfillment: {}", trackingId, fulfillmentId);
        
        // Verify fulfillment exists
        if (!fulfillmentRepository.existsById(fulfillmentId)) {
            throw new ResourceNotFoundException("Fulfillment", "id", fulfillmentId);
        }
        
        Tracking tracking = trackingRepository.findByIdAndFulfillmentId(trackingId, fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "id", trackingId));
        
        trackingRepository.delete(tracking);
        log.info("Deleted tracking with ID: {}", trackingId);
    }

    @Override
    public PagedResponse<TrackingResponse> list(
            UUID fulfillmentId,
            TrackingStatus status,
            String carrier,
            String trackingNumber,
            Instant from,
            Instant to,
            Pageable pageable) {
        
        log.debug("Listing tracking for fulfillment: {} with filters", fulfillmentId);
        
        // Verify fulfillment exists
        if (!fulfillmentRepository.existsById(fulfillmentId)) {
            throw new ResourceNotFoundException("Fulfillment", "id", fulfillmentId);
        }
        
        Page<Tracking> page = trackingRepository.findByFulfillmentWithFilters(
                fulfillmentId, status, carrier, trackingNumber, from, to, pageable);
        
        List<TrackingResponse> responses = page.getContent().stream()
                .map(trackingMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PagedResponse<TrackingResponse> searchByNumber(
            UUID fulfillmentId,
            String trackingNumber,
            String carrier,
            Pageable pageable) {
        
        log.debug("Searching tracking by number: {} for fulfillment: {}", trackingNumber, fulfillmentId);
        
        // Verify fulfillment exists
        if (!fulfillmentRepository.existsById(fulfillmentId)) {
            throw new ResourceNotFoundException("Fulfillment", "id", fulfillmentId);
        }
        
        Page<Tracking> page = trackingRepository.searchByNumber(fulfillmentId, trackingNumber, carrier, pageable);
        
        List<TrackingResponse> responses = page.getContent().stream()
                .map(trackingMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
