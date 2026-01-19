package com.fenix.platform.service;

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
import com.fenix.platform.service.impl.OrganizationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrganizationService.
 */
@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private OrganizationMapper organizationMapper;

    @InjectMocks
    private OrganizationServiceImpl organizationService;

    private UUID orgId;
    private Tenant tenant;
    private OrganizationResponse orgResponse;

    @BeforeEach
    void setUp() {
        orgId = UUID.randomUUID();
        tenant = Tenant.builder()
                .id(orgId)
                .name("Test Organization")
                .externalId("EXT-001")
                .status(OrgStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        orgResponse = OrganizationResponse.builder()
                .id(orgId)
                .name("Test Organization")
                .externalId("EXT-001")
                .status(OrgStatus.ACTIVE)
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .build();
    }

    @Nested
    @DisplayName("Create Organization Tests")
    class CreateOrganizationTests {

        @Test
        @DisplayName("Should create organization successfully")
        void shouldCreateOrganizationSuccessfully() {
            // Given
            OrganizationCreateRequest request = OrganizationCreateRequest.builder()
                    .name("New Organization")
                    .externalId("EXT-002")
                    .status(OrgStatus.ACTIVE)
                    .build();

            when(tenantRepository.existsByName(request.getName())).thenReturn(false);
            when(tenantRepository.existsByExternalId(request.getExternalId())).thenReturn(false);
            when(organizationMapper.toEntity(request)).thenReturn(tenant);
            when(tenantRepository.save(any(Tenant.class))).thenReturn(tenant);
            when(organizationMapper.toResponse(tenant)).thenReturn(orgResponse);

            // When
            OrganizationResponse result = organizationService.create(request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Test Organization");
            verify(tenantRepository).save(any(Tenant.class));
        }

        @Test
        @DisplayName("Should throw exception when name already exists")
        void shouldThrowExceptionWhenNameExists() {
            // Given
            OrganizationCreateRequest request = OrganizationCreateRequest.builder()
                    .name("Existing Organization")
                    .build();

            when(tenantRepository.existsByName(request.getName())).thenReturn(true);

            // When/Then
            assertThatThrownBy(() -> organizationService.create(request))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessageContaining("already exists");
        }
    }

    @Nested
    @DisplayName("Get Organization Tests")
    class GetOrganizationTests {

        @Test
        @DisplayName("Should get organization by ID")
        void shouldGetOrganizationById() {
            // Given
            when(tenantRepository.findById(orgId)).thenReturn(Optional.of(tenant));
            when(organizationMapper.toResponse(tenant)).thenReturn(orgResponse);

            // When
            OrganizationResponse result = organizationService.getById(orgId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(orgId);
        }

        @Test
        @DisplayName("Should throw exception when organization not found")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            UUID unknownId = UUID.randomUUID();
            when(tenantRepository.findById(unknownId)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> organizationService.getById(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("not found");
        }
    }

    @Nested
    @DisplayName("Update Organization Tests")
    class UpdateOrganizationTests {

        @Test
        @DisplayName("Should update organization successfully")
        void shouldUpdateOrganizationSuccessfully() {
            // Given
            OrganizationUpdateRequest request = OrganizationUpdateRequest.builder()
                    .name("Updated Organization")
                    .externalId("EXT-001")
                    .status(OrgStatus.ACTIVE)
                    .build();

            when(tenantRepository.findById(orgId)).thenReturn(Optional.of(tenant));
            when(tenantRepository.existsByName(request.getName())).thenReturn(false);
            when(tenantRepository.save(any(Tenant.class))).thenReturn(tenant);
            when(organizationMapper.toResponse(tenant)).thenReturn(orgResponse);

            // When
            OrganizationResponse result = organizationService.update(orgId, request);

            // Then
            assertThat(result).isNotNull();
            verify(organizationMapper).updateEntity(eq(tenant), eq(request));
            verify(tenantRepository).save(tenant);
        }
    }

    @Nested
    @DisplayName("Patch Organization Tests")
    class PatchOrganizationTests {

        @Test
        @DisplayName("Should patch organization successfully")
        void shouldPatchOrganizationSuccessfully() {
            // Given
            OrganizationPatchRequest request = OrganizationPatchRequest.builder()
                    .status(OrgStatus.INACTIVE)
                    .build();

            when(tenantRepository.findById(orgId)).thenReturn(Optional.of(tenant));
            when(tenantRepository.save(any(Tenant.class))).thenReturn(tenant);
            when(organizationMapper.toResponse(tenant)).thenReturn(orgResponse);

            // When
            OrganizationResponse result = organizationService.patch(orgId, request);

            // Then
            assertThat(result).isNotNull();
            verify(organizationMapper).patchEntity(eq(tenant), eq(request));
            verify(tenantRepository).save(tenant);
        }
    }

    @Nested
    @DisplayName("Delete Organization Tests")
    class DeleteOrganizationTests {

        @Test
        @DisplayName("Should delete organization successfully")
        void shouldDeleteOrganizationSuccessfully() {
            // Given
            when(tenantRepository.existsById(orgId)).thenReturn(true);

            // When
            organizationService.delete(orgId);

            // Then
            verify(tenantRepository).deleteById(orgId);
        }

        @Test
        @DisplayName("Should throw exception when organization not found")
        void shouldThrowExceptionWhenNotFound() {
            // Given
            UUID unknownId = UUID.randomUUID();
            when(tenantRepository.existsById(unknownId)).thenReturn(false);

            // When/Then
            assertThatThrownBy(() -> organizationService.delete(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("List Organizations Tests")
    class ListOrganizationsTests {

        @Test
        @DisplayName("Should list organizations with pagination")
        void shouldListOrganizationsWithPagination() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Tenant> tenantPage = new PageImpl<>(List.of(tenant), pageable, 1);

            when(tenantRepository.findWithFilters(any(), any(), any(), any(), eq(pageable)))
                    .thenReturn(tenantPage);
            when(organizationMapper.toResponse(tenant)).thenReturn(orgResponse);

            // When
            PagedResponse<OrganizationResponse> result = organizationService.list(
                    null, null, null, null, pageable);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getData()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getPage()).isEqualTo(0);
        }
    }
}
