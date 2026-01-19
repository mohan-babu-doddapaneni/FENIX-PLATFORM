package com.fenix.platform.controller;

import com.fenix.platform.dto.request.WebsiteCreateRequest;
import com.fenix.platform.dto.request.WebsitePatchRequest;
import com.fenix.platform.dto.request.WebsiteUpdateRequest;
import com.fenix.platform.dto.response.PagedResponse;
import com.fenix.platform.dto.response.WebsiteResponse;
import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import com.fenix.platform.service.WebsiteService;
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
 * REST controller for Website (Store) operations.
 */
@Slf4j
@RestController
@RequestMapping("/organizations/{orgId}/websites")
@RequiredArgsConstructor
@Tag(name = "Websites", description = "Website management APIs")
public class WebsiteController {

    private final WebsiteService websiteService;

    @PostMapping
    @Operation(summary = "Create website for organization")
    public ResponseEntity<WebsiteResponse> createWebsite(
            @PathVariable UUID orgId,
            @Valid @RequestBody WebsiteCreateRequest request) {
        log.info("REST request to create website for organization: {}", orgId);
        WebsiteResponse response = websiteService.create(orgId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search websites for organization (date range + pagination)")
    public ResponseEntity<PagedResponse<WebsiteResponse>> listWebsites(
            @PathVariable UUID orgId,
            @Parameter(description = "Filter by status")
            @RequestParam(required = false) WebsiteStatus status,
            @Parameter(description = "Filter by platform")
            @RequestParam(required = false) Platform platform,
            @Parameter(description = "Filter by code (contains)")
            @RequestParam(required = false) String code,
            @Parameter(description = "Filter by domain (contains)")
            @RequestParam(required = false) String domain,
            @Parameter(description = "Start datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End datetime (inclusive), ISO-8601")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        
        log.debug("REST request to list websites for organization: {}", orgId);
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<WebsiteResponse> response = websiteService.list(
                orgId, status, platform, code, domain, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search websites within an organization by websiteId/code/domain")
    public ResponseEntity<PagedResponse<WebsiteResponse>> searchWebsites(
            @PathVariable UUID orgId,
            @Parameter(description = "Website UUID (returns one item if exact match)")
            @RequestParam(required = false) UUID websiteId,
            @Parameter(description = "Code to search")
            @RequestParam(required = false) String code,
            @Parameter(description = "Domain to search")
            @RequestParam(required = false) String domain,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.debug("REST request to search websites for organization: {}", orgId);
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<WebsiteResponse> response = websiteService.search(orgId, websiteId, code, domain, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{websiteId}")
    @Operation(summary = "Get website by id")
    public ResponseEntity<WebsiteResponse> getWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        log.debug("REST request to get website: {} for organization: {}", websiteId, orgId);
        WebsiteResponse response = websiteService.getById(orgId, websiteId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{websiteId}")
    @Operation(summary = "Update website (full replace)")
    public ResponseEntity<WebsiteResponse> updateWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody WebsiteUpdateRequest request) {
        log.info("REST request to update website: {} for organization: {}", websiteId, orgId);
        WebsiteResponse response = websiteService.update(orgId, websiteId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{websiteId}")
    @Operation(summary = "Update website (partial)")
    public ResponseEntity<WebsiteResponse> patchWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody WebsitePatchRequest request) {
        log.info("REST request to patch website: {} for organization: {}", websiteId, orgId);
        WebsiteResponse response = websiteService.patch(orgId, websiteId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{websiteId}")
    @Operation(summary = "Delete website")
    public ResponseEntity<Void> deleteWebsite(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        log.info("REST request to delete website: {} for organization: {}", websiteId, orgId);
        websiteService.delete(orgId, websiteId);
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
