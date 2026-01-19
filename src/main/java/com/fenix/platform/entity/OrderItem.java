package com.fenix.platform.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * OrderItem entity - represents a line item within an order.
 * Maps to the 'order_items' table in the database.
 */
@Entity
@Table(name = "order_items",
       uniqueConstraints = @UniqueConstraint(name = "uk_order_line", 
                                             columnNames = {"tenant_id", "order_id", "external_line_item_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_item_id", updatable = false, nullable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "external_line_item_id", length = 128)
    private String externalLineItemId;

    @Column(name = "sku", length = 128)
    private String sku;

    @Column(name = "title", length = 512)
    private String title;

    @Column(name = "quantity_ordered", nullable = false)
    @Builder.Default
    private Integer quantityOrdered = 0;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (quantityOrdered == null) {
            quantityOrdered = 0;
        }
        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
