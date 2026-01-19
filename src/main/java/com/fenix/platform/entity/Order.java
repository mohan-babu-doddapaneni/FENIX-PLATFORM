package com.fenix.platform.entity;

import com.fenix.platform.enums.FinancialStatus;
import com.fenix.platform.enums.FulfillmentOverallStatus;
import com.fenix.platform.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Order entity - represents an eCommerce order.
 * Maps to the 'orders' table in the database.
 */
@Entity
@Table(name = "orders",
       uniqueConstraints = @UniqueConstraint(name = "uk_order_external", 
                                             columnNames = {"tenant_id", "store_id", "external_order_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "order_id", updatable = false, nullable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "external_order_id", nullable = false, length = 128)
    private String externalOrderId;

    @Column(name = "external_order_number", length = 128)
    private String externalOrderNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus status = OrderStatus.CREATED;

    @Enumerated(EnumType.STRING)
    @Column(name = "financial_status", nullable = false)
    private FinancialStatus financialStatus = FinancialStatus.UNKNOWN;

    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_status", nullable = false)
    private FulfillmentOverallStatus fulfillmentStatus = FulfillmentOverallStatus.UNKNOWN;

    @Column(name = "customer_email", length = 320)
    private String customerEmail;

    @Column(name = "order_total_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal orderTotal = BigDecimal.ZERO;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "order_created_at")
    private LocalDateTime orderCreatedAt;

    @Column(name = "order_updated_at")
    private LocalDateTime orderUpdatedAt;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt;

    @Column(name = "raw_payload_json", columnDefinition = "JSON")
    private String rawPayloadJson;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Fulfillment> fulfillments = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        ingestedAt = Instant.now();
        if (status == null) {
            status = OrderStatus.CREATED;
        }
        if (financialStatus == null) {
            financialStatus = FinancialStatus.UNKNOWN;
        }
        if (fulfillmentStatus == null) {
            fulfillmentStatus = FulfillmentOverallStatus.UNKNOWN;
        }
        if (orderTotal == null) {
            orderTotal = BigDecimal.ZERO;
        }
    }

    // Note: No automatic updatedAt - follows DB schema where only ingested_at is managed by app
}
