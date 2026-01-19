package com.fenix.platform.repository;

import com.fenix.platform.entity.Tracking;
import com.fenix.platform.enums.TrackingStatus;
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
 * Repository for Tracking entity.
 */
@Repository
public interface TrackingRepository extends JpaRepository<Tracking, UUID> {

    Optional<Tracking> findByIdAndFulfillmentId(UUID id, UUID fulfillmentId);

    Optional<Tracking> findByTenantIdAndTrackingNumber(UUID tenantId, String trackingNumber);

    boolean existsByTenantIdAndTrackingNumber(UUID tenantId, String trackingNumber);

    /**
     * Find tracking with optional filters for a given fulfillment.
     */
    @Query("SELECT t FROM Tracking t WHERE " +
           "t.fulfillment.id = :fulfillmentId AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:carrier IS NULL OR LOWER(t.carrier) LIKE LOWER(CONCAT('%', :carrier, '%'))) AND " +
           "(:trackingNumber IS NULL OR t.trackingNumber = :trackingNumber) AND " +
           "(:from IS NULL OR t.updatedAt >= :from) AND " +
           "(:to IS NULL OR t.updatedAt <= :to)")
    Page<Tracking> findByFulfillmentWithFilters(
            @Param("fulfillmentId") UUID fulfillmentId,
            @Param("status") TrackingStatus status,
            @Param("carrier") String carrier,
            @Param("trackingNumber") String trackingNumber,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    /**
     * Search by tracking number within a fulfillment.
     */
    @Query("SELECT t FROM Tracking t WHERE " +
           "t.fulfillment.id = :fulfillmentId AND " +
           "t.trackingNumber = :trackingNumber AND " +
           "(:carrier IS NULL OR t.carrier = :carrier)")
    Page<Tracking> searchByNumber(
            @Param("fulfillmentId") UUID fulfillmentId,
            @Param("trackingNumber") String trackingNumber,
            @Param("carrier") String carrier,
            Pageable pageable);

    Page<Tracking> findByFulfillmentId(UUID fulfillmentId, Pageable pageable);

    Page<Tracking> findByTenantId(UUID tenantId, Pageable pageable);
}
