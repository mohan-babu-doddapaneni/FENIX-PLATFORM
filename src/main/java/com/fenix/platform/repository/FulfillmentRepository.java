package com.fenix.platform.repository;

import com.fenix.platform.entity.Fulfillment;
import com.fenix.platform.enums.FulfillmentStatus;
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
 * Repository for Fulfillment entity.
 */
@Repository
public interface FulfillmentRepository extends JpaRepository<Fulfillment, UUID> {

    Optional<Fulfillment> findByIdAndOrderId(UUID id, UUID orderId);

    Optional<Fulfillment> findByTenantIdAndOrderIdAndExternalFulfillmentId(
            UUID tenantId, UUID orderId, String externalFulfillmentId);

    boolean existsByTenantIdAndOrderIdAndExternalFulfillmentId(
            UUID tenantId, UUID orderId, String externalFulfillmentId);

    /**
     * Find fulfillments with optional filters for a given order.
     */
    @Query("SELECT f FROM Fulfillment f WHERE " +
           "f.order.id = :orderId AND " +
           "(:status IS NULL OR f.status = :status) AND " +
           "(:carrier IS NULL OR LOWER(f.carrier) LIKE LOWER(CONCAT('%', :carrier, '%'))) AND " +
           "(:from IS NULL OR f.updatedAt >= :from) AND " +
           "(:to IS NULL OR f.updatedAt <= :to)")
    Page<Fulfillment> findByOrderWithFilters(
            @Param("orderId") UUID orderId,
            @Param("status") FulfillmentStatus status,
            @Param("carrier") String carrier,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    /**
     * Search by external fulfillment ID.
     */
    @Query("SELECT f FROM Fulfillment f WHERE " +
           "f.order.id = :orderId AND " +
           "f.externalFulfillmentId = :externalFulfillmentId")
    Page<Fulfillment> searchByExternal(
            @Param("orderId") UUID orderId,
            @Param("externalFulfillmentId") String externalFulfillmentId,
            Pageable pageable);

    Page<Fulfillment> findByOrderId(UUID orderId, Pageable pageable);

    Page<Fulfillment> findByTenantId(UUID tenantId, Pageable pageable);
}
