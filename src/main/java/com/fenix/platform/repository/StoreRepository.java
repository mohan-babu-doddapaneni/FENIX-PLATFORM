package com.fenix.platform.repository;

import com.fenix.platform.entity.Store;
import com.fenix.platform.enums.Platform;
import com.fenix.platform.enums.WebsiteStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Store (Website) entity.
 */
@Repository
public interface StoreRepository extends JpaRepository<Store, UUID> {

    Optional<Store> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<Store> findByTenantIdAndCode(UUID tenantId, String code);

    boolean existsByTenantIdAndCode(UUID tenantId, String code);

    /**
     * Find websites with optional filters for a given organization.
     */
    @Query("SELECT s FROM Store s WHERE " +
           "s.tenant.id = :tenantId AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:platform IS NULL OR s.platform = :platform) AND " +
           "(:code IS NULL OR LOWER(s.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
           "(:domain IS NULL OR LOWER(s.domain) LIKE LOWER(CONCAT('%', :domain, '%'))) AND " +
           "(:from IS NULL OR s.updatedAt >= :from) AND " +
           "(:to IS NULL OR s.updatedAt <= :to)")
    Page<Store> findByTenantWithFilters(
            @Param("tenantId") UUID tenantId,
            @Param("status") WebsiteStatus status,
            @Param("platform") Platform platform,
            @Param("code") String code,
            @Param("domain") String domain,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    /**
     * Search websites by various criteria.
     */
    @Query("SELECT s FROM Store s WHERE " +
           "s.tenant.id = :tenantId AND " +
           "(:websiteId IS NULL OR s.id = :websiteId) AND " +
           "(:code IS NULL OR LOWER(s.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
           "(:domain IS NULL OR LOWER(s.domain) LIKE LOWER(CONCAT('%', :domain, '%')))")
    Page<Store> searchByTenant(
            @Param("tenantId") UUID tenantId,
            @Param("websiteId") UUID websiteId,
            @Param("code") String code,
            @Param("domain") String domain,
            Pageable pageable);

    Page<Store> findByTenantId(UUID tenantId, Pageable pageable);
}
