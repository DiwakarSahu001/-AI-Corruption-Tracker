package com.corruptiontracker.analytics.repository;

import com.corruptiontracker.analytics.entity.MetricCounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MetricCounterRepository extends JpaRepository<MetricCounter, Long> {

    Optional<MetricCounter> findByMetricKeyAndDimensionKeyAndPeriodKey(
            String metricKey, String dimensionKey, String periodKey);

    List<MetricCounter> findByMetricKey(String metricKey);

    List<MetricCounter> findByMetricKeyAndPeriodKey(String metricKey, String periodKey);

    @Modifying
    @Query("""
        UPDATE MetricCounter m SET m.countValue = m.countValue + :delta, m.updatedAt = CURRENT_TIMESTAMP
        WHERE m.metricKey = :metricKey AND m.dimensionKey = :dimensionKey AND m.periodKey = :periodKey
        """)
    int increment(@Param("metricKey") String metricKey,
                  @Param("dimensionKey") String dimensionKey,
                  @Param("periodKey") String periodKey,
                  @Param("delta") long delta);
}
