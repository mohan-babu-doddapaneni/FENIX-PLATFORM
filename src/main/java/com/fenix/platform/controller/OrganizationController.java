package com.fenix.platform.controller;

import com.fenix.platform.dto.request.OrganizationCreateRequest;
import com.fenix.platform.dto.request.OrganizationPatchRequest;
import com.fenix.platform.dto.request.OrganizationUpdateRequest;
import com.fenix.platform.dto.response.OrganizationResponse;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.enums.OrgStatus;
import com.fenix.platform.service.OrganizationService;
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
 * REST controller for Organization (Tenant) operations.
 */
@Slf4j
@RestController
@RequestMapping("/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization management APIs")
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    @Operation(summary = "Create organization")
    public ResponseEntity<OrganizationResponse> createOrganization(
            @Valid @RequestBody OrganizationCreateRequest request) {
        log.info("REST request to create organization: {}", request.getName());
        OrganizationResponse response = organizationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search organizations (date range + pagination)")
    public ResponseEntity<PagedResponse<OrganizationResponse>> listOrganizations(
            @Parameter(description = "Filter by status")
            @RequestParam(required = false) OrgStatus status,
            @Parameter(description = "Name contains (case-insensitive)")
            @RequestParam(required = false) String name,
            @Parameter(description = "Start datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @Parameter(description = "0-based page index")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1-500)")
            @RequestParam(defaultValue = "50") int size,
            @Parameter(description = "Sorting, e.g. createdAt,desc or updatedAt,asc")
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        log.debug("REST request to list organizations");
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<OrganizationResponse> response = organizationService.list(status, name, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search organizations by external/reference id")
    public ResponseEntity<PagedResponse<OrganizationResponse>> searchOrganizations(
            @Parameter(description = "External ID to search", required = true)
            @RequestParam String externalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.debug("REST request to search organizations by externalId: {}", externalId);
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<OrganizationResponse> response = organizationService.searchByExternalId(externalId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get organization by id")
    public ResponseEntity<OrganizationResponse> getOrganization(
            @Parameter(description = "Organization UUID", required = true)
            @PathVariable UUID id) {
        log.debug("REST request to get organization: {}", id);
        OrganizationResponse response = organizationService.getById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update organization (full replace)")
    public ResponseEntity<OrganizationResponse> updateOrganization(
            @PathVariable UUID id,
            @Valid @RequestBody OrganizationUpdateRequest request) {
        log.info("REST request to update organization: {}", id);
        OrganizationResponse response = organizationService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update organization (partial)")
    public ResponseEntity<OrganizationResponse> patchOrganization(
            @PathVariable UUID id,
            @Valid @RequestBody OrganizationPatchRequest request) {
        log.info("REST request to patch organization: {}", id);
        OrganizationResponse response = organizationService.patch(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete organization")
    public ResponseEntity<Void> deleteOrganization(@PathVariable UUID id) {
        log.info("REST request to delete organization: {}", id);
        organizationService.delete(id);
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
