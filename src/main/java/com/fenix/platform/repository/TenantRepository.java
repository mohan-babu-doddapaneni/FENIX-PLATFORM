package com.fenix.platform.repository;

import com.fenix.platform.entity.Tenant;
import com.fenix.platform.enums.OrgStatus;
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
 * Repository for Tenant (Organization) entity.
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findByName(String name);

    Optional<Tenant> findByExternalId(String externalId);

    boolean existsByName(String name);

    boolean existsByExternalId(String externalId);

    /**
     * Find organizations with optional filters.
     */
    @Query("SELECT t FROM Tenant t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:name IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:from IS NULL OR t.updatedAt >= :from) AND " +
           "(:to IS NULL OR t.updatedAt <= :to)")
    Page<Tenant> findWithFilters(
            @Param("status") OrgStatus status,
            @Param("name") String name,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    /**
     * Search by external ID.
     */
    Page<Tenant> findByExternalIdContainingIgnoreCase(String externalId, Pageable pageable);
}
