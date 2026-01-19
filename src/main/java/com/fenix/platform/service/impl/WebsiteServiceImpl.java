package com.fenix.platform.service.impl;

import com.fenix.platform.dto.request.WebsiteCreateRequest;
import com.fenix.platform.dto.request.WebsitePatchRequest;
import com.fenix.platform.dto.request.WebsiteUpdateRequest;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.dto.response.WebsiteResponse;
import com.fenix.platform.entity.Store;
import com.fenix.platform.entity.Tenant;
import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import com.fenix.platform.exception.DuplicateResourceException;
import com.fenix.platform.exception.ResourceNotFoundException;
import com.fenix.platform.mapper.WebsiteMapper;
import com.fenix.platform.repository.StoreRepository;
import com.fenix.platform.repository.TenantRepository;
import com.fenix.platform.service.WebsiteService;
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
 * Implementation of WebsiteService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WebsiteServiceImpl implements WebsiteService {

    private final StoreRepository storeRepository;
    private final TenantRepository tenantRepository;
    private final WebsiteMapper websiteMapper;

    @Override
    @Transactional
    public WebsiteResponse create(UUID orgId, WebsiteCreateRequest request) {
        log.info("Creating website with code: {} for organization: {}", request.getCode(), orgId);
        
        Tenant tenant = tenantRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", orgId));
        
        // Check for duplicate code within organization
        if (storeRepository.existsByTenantIdAndCode(orgId, request.getCode())) {
            throw new DuplicateResourceException("Website", "code", request.getCode());
        }
        
        Store store = websiteMapper.toEntity(request);
        store.setTenant(tenant);
        store = storeRepository.save(store);
        
        log.info("Created website with ID: {}", store.getId());
        return websiteMapper.toResponse(store);
    }

    @Override
    public WebsiteResponse getById(UUID orgId, UUID websiteId) {
        log.debug("Getting website by ID: {} for organization: {}", websiteId, orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Store store = storeRepository.findByIdAndTenantId(websiteId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", "id", websiteId));
        
        return websiteMapper.toResponse(store);
    }

    @Override
    @Transactional
    public WebsiteResponse update(UUID orgId, UUID websiteId, WebsiteUpdateRequest request) {
        log.info("Updating website with ID: {} for organization: {}", websiteId, orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Store store = storeRepository.findByIdAndTenantId(websiteId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", "id", websiteId));
        
        // Check for duplicate code if changed
        if (!store.getCode().equals(request.getCode()) && 
            storeRepository.existsByTenantIdAndCode(orgId, request.getCode())) {
            throw new DuplicateResourceException("Website", "code", request.getCode());
        }
        
        websiteMapper.updateEntity(store, request);
        store = storeRepository.save(store);
        
        log.info("Updated website with ID: {}", websiteId);
        return websiteMapper.toResponse(store);
    }

    @Override
    @Transactional
    public WebsiteResponse patch(UUID orgId, UUID websiteId, WebsitePatchRequest request) {
        log.info("Patching website with ID: {} for organization: {}", websiteId, orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Store store = storeRepository.findByIdAndTenantId(websiteId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", "id", websiteId));
        
        // Check for duplicate code if provided and changed
        if (request.getCode() != null && 
            !request.getCode().equals(store.getCode()) && 
            storeRepository.existsByTenantIdAndCode(orgId, request.getCode())) {
            throw new DuplicateResourceException("Website", "code", request.getCode());
        }
        
        websiteMapper.patchEntity(store, request);
        store = storeRepository.save(store);
        
        log.info("Patched website with ID: {}", websiteId);
        return websiteMapper.toResponse(store);
    }

    @Override
    @Transactional
    public void delete(UUID orgId, UUID websiteId) {
        log.info("Deleting website with ID: {} for organization: {}", websiteId, orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Store store = storeRepository.findByIdAndTenantId(websiteId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", "id", websiteId));
        
        storeRepository.delete(store);
        log.info("Deleted website with ID: {}", websiteId);
    }

    @Override
    public PagedResponse<WebsiteResponse> list(
            UUID orgId,
            WebsiteStatus status,
            Platform platform,
            String code,
            String domain,
            Instant from,
            Instant to,
            Pageable pageable) {
        
        log.debug("Listing websites for organization: {} with filters", orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Page<Store> page = storeRepository.findByTenantWithFilters(
                orgId, status, platform, code, domain, from, to, pageable);
        
        List<WebsiteResponse> responses = page.getContent().stream()
                .map(websiteMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PagedResponse<WebsiteResponse> search(
            UUID orgId,
            UUID websiteId,
            String code,
            String domain,
            Pageable pageable) {
        
        log.debug("Searching websites for organization: {}", orgId);
        
        // Verify organization exists
        if (!tenantRepository.existsById(orgId)) {
            throw new ResourceNotFoundException("Organization", "id", orgId);
        }
        
        Page<Store> page = storeRepository.searchByTenant(orgId, websiteId, code, domain, pageable);
        
        List<WebsiteResponse> responses = page.getContent().stream()
                .map(websiteMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
