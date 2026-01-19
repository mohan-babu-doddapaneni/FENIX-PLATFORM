package com.fenix.platform.service.impl;

import com.fenix.platform.dto.request.OrganizationCreateRequest;
import com.fenix.platform.dto.request.OrganizationPatchRequest;
import com.fenix.platform.dto.request.OrganizationUpdateRequest;
import com.fenix.platform.dto.response.OrganizationResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.entity.Tenant;
import com.fenix.platform.enums.OrgStatus;
import com.fenix.platform.exception.DuplicateResourceException;
import com.fenix.platform.exception.ResourceNotFoundException;
import com.fenix.platform.mapper.OrganizationMapper;
import com.fenix.platform.repository.TenantRepository;
import com.fenix.platform.service.OrganizationService;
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
 * Implementation of OrganizationService.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrganizationServiceImpl implements OrganizationService {

    private final TenantRepository tenantRepository;
    private final OrganizationMapper organizationMapper;

    @Override
    @Transactional
    public OrganizationResponse create(OrganizationCreateRequest request) {
        log.info("Creating organization with name: {}", request.getName());
        
        // Check for duplicate name
        if (tenantRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Organization", "name", request.getName());
        }
        
        // Check for duplicate external ID if provided
        if (request.getExternalId() != null && tenantRepository.existsByExternalId(request.getExternalId())) {
            throw new DuplicateResourceException("Organization", "externalId", request.getExternalId());
        }
        
        Tenant tenant = organizationMapper.toEntity(request);
        tenant = tenantRepository.save(tenant);
        
        log.info("Created organization with ID: {}", tenant.getId());
        return organizationMapper.toResponse(tenant);
    }

    @Override
    public OrganizationResponse getById(UUID id) {
        log.debug("Getting organization by ID: {}", id);
        
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));
        
        return organizationMapper.toResponse(tenant);
    }

    @Override
    @Transactional
    public OrganizationResponse update(UUID id, OrganizationUpdateRequest request) {
        log.info("Updating organization with ID: {}", id);
        
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));
        
        // Check for duplicate name if changed
        if (!tenant.getName().equals(request.getName()) && tenantRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Organization", "name", request.getName());
        }
        
        // Check for duplicate external ID if changed
        if (request.getExternalId() != null && 
            !request.getExternalId().equals(tenant.getExternalId()) &&
            tenantRepository.existsByExternalId(request.getExternalId())) {
            throw new DuplicateResourceException("Organization", "externalId", request.getExternalId());
        }
        
        organizationMapper.updateEntity(tenant, request);
        tenant = tenantRepository.save(tenant);
        
        log.info("Updated organization with ID: {}", id);
        return organizationMapper.toResponse(tenant);
    }

    @Override
    @Transactional
    public OrganizationResponse patch(UUID id, OrganizationPatchRequest request) {
        log.info("Patching organization with ID: {}", id);
        
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));
        
        // Check for duplicate name if provided and changed
        if (request.getName() != null && 
            !request.getName().equals(tenant.getName()) && 
            tenantRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Organization", "name", request.getName());
        }
        
        // Check for duplicate external ID if provided and changed
        if (request.getExternalId() != null && 
            !request.getExternalId().equals(tenant.getExternalId()) &&
            tenantRepository.existsByExternalId(request.getExternalId())) {
            throw new DuplicateResourceException("Organization", "externalId", request.getExternalId());
        }
        
        organizationMapper.patchEntity(tenant, request);
        tenant = tenantRepository.save(tenant);
        
        log.info("Patched organization with ID: {}", id);
        return organizationMapper.toResponse(tenant);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("Deleting organization with ID: {}", id);
        
        if (!tenantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Organization", "id", id);
        }
        
        tenantRepository.deleteById(id);
        log.info("Deleted organization with ID: {}", id);
    }

    @Override
    public PagedResponse<OrganizationResponse> list(
            OrgStatus status,
            String name,
            Instant from,
            Instant to,
            Pageable pageable) {
        
        log.debug("Listing organizations with filters - status: {}, name: {}, from: {}, to: {}", 
                  status, name, from, to);
        
        Page<Tenant> page = tenantRepository.findWithFilters(status, name, from, to, pageable);
        
        List<OrganizationResponse> responses = page.getContent().stream()
                .map(organizationMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PagedResponse<OrganizationResponse> searchByExternalId(String externalId, Pageable pageable) {
        log.debug("Searching organizations by externalId: {}", externalId);
        
        Page<Tenant> page = tenantRepository.findByExternalIdContainingIgnoreCase(externalId, pageable);
        
        List<OrganizationResponse> responses = page.getContent().stream()
                .map(organizationMapper::toResponse)
                .collect(Collectors.toList());
        
        return PagedResponse.of(responses, page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
