package com.fenix.platform.repository;

import com.fenix.platform.entity.Order;
import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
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
 * Repository for Order entity.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByTenantIdAndStoreIdAndExternalOrderId(UUID tenantId, UUID storeId, String externalOrderId);

    Optional<Order> findByIdAndTenantId(UUID id, UUID tenantId);

    boolean existsByTenantIdAndStoreIdAndExternalOrderId(UUID tenantId, UUID storeId, String externalOrderId);

    /**
     * Search orders with optional filters.
     */
    @Query("SELECT o FROM Order o WHERE " +
           "o.tenant.id = :orgId AND " +
           "(:websiteId IS NULL OR o.store.id = :websiteId) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:financialStatus IS NULL OR o.financialStatus = :financialStatus) AND " +
           "(:fulfillmentStatus IS NULL OR o.fulfillmentStatus = :fulfillmentStatus) AND " +
           "(:from IS NULL OR o.ingestedAt >= :from) AND " +
           "(:to IS NULL OR o.ingestedAt <= :to)")
    Page<Order> findWithFilters(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("status") OrderStatus status,
            @Param("financialStatus") FinancialStatus financialStatus,
            @Param("fulfillmentStatus") FulfillmentOverallStatus fulfillmentStatus,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    /**
     * Search by external order ID or number.
     */
    @Query("SELECT o FROM Order o WHERE " +
           "o.tenant.id = :orgId AND " +
           "(:websiteId IS NULL OR o.store.id = :websiteId) AND " +
           "(:externalOrderId IS NULL OR o.externalOrderId = :externalOrderId) AND " +
           "(:externalOrderNumber IS NULL OR o.externalOrderNumber = :externalOrderNumber)")
    Page<Order> searchByExternal(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("externalOrderId") String externalOrderId,
            @Param("externalOrderNumber") String externalOrderNumber,
            Pageable pageable);

    Page<Order> findByTenantId(UUID tenantId, Pageable pageable);

    Page<Order> findByStoreId(UUID storeId, Pageable pageable);
}
