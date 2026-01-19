package com.fenix.platform.entity;

import com.fenix.platform.enums.TrackingEventSource;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * TrackingEvent entity - represents a tracking event/checkpoint.
 * Maps to the 'tracking_events' table in the database.
 */
@Entity
@Table(name = "tracking_events",
       uniqueConstraints = @UniqueConstraint(name = "uk_event_hash", 
                                             columnNames = {"tenant_id", "event_hash"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "tracking_event_id", updatable = false, nullable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tracking_id", nullable = false)
    private Tracking tracking;

    @Column(name = "event_time", nullable = false)
    private LocalDateTime eventTime;

    @Column(name = "event_code", nullable = false, length = 64)
    private String eventCode;

    @Column(name = "event_description", length = 512)
    private String eventDescription;

    @Column(name = "event_city", length = 128)
    private String eventCity;

    @Column(name = "event_state", length = 128)
    private String eventState;

    @Column(name = "event_country", length = 128)
    private String eventCountry;

    @Column(name = "event_zip", length = 32)
    private String eventZip;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private TrackingEventSource source = TrackingEventSource.OTHER;

    @Column(name = "event_hash", nullable = false, length = 64)
    private String eventHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        if (source == null) {
            source = TrackingEventSource.OTHER;
        }
    }
}
