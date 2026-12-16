package com.corruptiontracker.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "metric_counters", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"metric_key", "dimension_key", "period_key"})
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MetricCounter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "metric_key", nullable = false, length = 80)
    private String metricKey; // TOTAL, BY_STATUS, BY_CATEGORY, BY_PRIORITY, BY_MONTH, BY_LOCATION

    @Column(name = "dimension_key", nullable = false, length = 120)
    private String dimensionKey; // e.g. SUBMITTED, BRIBERY, HIGH, 2026-11, Gujarat

    @Column(name = "period_key", nullable = false, length = 40)
    private String periodKey; // ALL or YYYY-MM

    @Column(nullable = false)
    private long countValue;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
