package com.corruptiontracker.analytics.service;

import com.corruptiontracker.analytics.entity.MetricCounter;
import com.corruptiontracker.analytics.entity.ProcessedAnalyticsEvent;
import com.corruptiontracker.analytics.repository.MetricCounterRepository;
import com.corruptiontracker.analytics.repository.ProcessedAnalyticsEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final MetricCounterRepository metricRepository;
    private final ProcessedAnalyticsEventRepository processedRepository;

    @Transactional
    public void processEvent(UUID eventId, String eventType, Map<String, Object> payload) {
        if (eventId != null && processedRepository.existsByEventId(eventId)) {
            log.info("Analytics duplicate event ignored: {}", eventId);
            return;
        }

        String status = str(payload != null ? payload.get("status") : null);
        String category = str(payload != null ? payload.get("category") : null);
        String priority = str(payload != null ? payload.get("priority") : null);
        String location = str(payload != null ? payload.get("location") : null);
        String month = YearMonth.now().toString();

        if ("COMPLAINT_CREATED".equals(eventType)) {
            bump("TOTAL", "ALL", "ALL", 1);
            bump("TOTAL", "ALL", month, 1);
            if (!status.isBlank()) bump("BY_STATUS", status, "ALL", 1);
            if (!category.isBlank()) bump("BY_CATEGORY", category, "ALL", 1);
            if (!priority.isBlank()) bump("BY_PRIORITY", priority, "ALL", 1);
            if (!location.isBlank()) bump("BY_LOCATION", simplifyLocation(location), "ALL", 1);
            bump("BY_MONTH", month, "ALL", 1);
        } else if ("COMPLAINT_STATUS_CHANGED".equals(eventType)
                || "COMPLAINT_RESOLVED".equals(eventType)
                || "COMPLAINT_REJECTED".equals(eventType)
                || "COMPLAINT_CLOSED".equals(eventType)
                || "COMPLAINT_ASSIGNED".equals(eventType)) {
            if (!status.isBlank()) bump("BY_STATUS", status, "ALL", 1);
            if ("COMPLAINT_RESOLVED".equals(eventType) || "RESOLVED".equals(status)) {
                bump("RESOLVED", "ALL", "ALL", 1);
                bump("RESOLVED", "ALL", month, 1);
            }
            if ("COMPLAINT_REJECTED".equals(eventType) || "REJECTED".equals(status)) {
                bump("REJECTED", "ALL", "ALL", 1);
            }
        }

        if (eventId != null) {
            try {
                processedRepository.save(ProcessedAnalyticsEvent.builder()
                        .eventId(eventId)
                        .eventType(eventType)
                        .build());
            } catch (DataIntegrityViolationException ignored) {}
        }
    }

    private void bump(String metric, String dimension, String period, long delta) {
        int updated = metricRepository.increment(metric, dimension, period, delta);
        if (updated == 0) {
            try {
                metricRepository.save(MetricCounter.builder()
                        .metricKey(metric)
                        .dimensionKey(dimension)
                        .periodKey(period)
                        .countValue(delta)
                        .build());
            } catch (DataIntegrityViolationException e) {
                metricRepository.increment(metric, dimension, period, delta);
            }
        }
    }

    @Transactional(readOnly = true)
    public Map<String, Object> overview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalComplaints", get("TOTAL", "ALL", "ALL"));
        m.put("resolved", get("RESOLVED", "ALL", "ALL"));
        m.put("rejected", get("REJECTED", "ALL", "ALL"));
        m.put("byStatus", mapMetric("BY_STATUS"));
        long total = get("TOTAL", "ALL", "ALL");
        long resolved = get("RESOLVED", "ALL", "ALL");
        m.put("resolutionRate", total == 0 ? 0.0 : (double) resolved / total);
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> categories() {
        return mapMetric("BY_CATEGORY");
    }

    @Transactional(readOnly = true)
    public Map<String, Long> priorities() {
        return mapMetric("BY_PRIORITY");
    }

    @Transactional(readOnly = true)
    public Map<String, Long> locations() {
        return mapMetric("BY_LOCATION");
    }

    @Transactional(readOnly = true)
    public Map<String, Long> monthlyTrends() {
        return mapMetric("BY_MONTH");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> resolution() {
        long total = get("TOTAL", "ALL", "ALL");
        long resolved = get("RESOLVED", "ALL", "ALL");
        long rejected = get("REJECTED", "ALL", "ALL");
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", total);
        m.put("resolved", resolved);
        m.put("rejected", rejected);
        m.put("pendingEstimate", Math.max(0, total - resolved - rejected));
        m.put("resolutionRate", total == 0 ? 0.0 : (double) resolved / total);
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard() {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("overview", overview());
        d.put("categories", categories());
        d.put("priorities", priorities());
        d.put("monthlyTrends", monthlyTrends());
        d.put("locations", locations());
        d.put("resolution", resolution());
        return d;
    }

    private long get(String metric, String dimension, String period) {
        return metricRepository.findByMetricKeyAndDimensionKeyAndPeriodKey(metric, dimension, period)
                .map(MetricCounter::getCountValue)
                .orElse(0L);
    }

    private Map<String, Long> mapMetric(String metricKey) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (MetricCounter c : metricRepository.findByMetricKey(metricKey)) {
            if ("ALL".equals(c.getPeriodKey()) || "BY_MONTH".equals(metricKey)) {
                map.merge(c.getDimensionKey(), c.getCountValue(), Long::sum);
            }
        }
        return map;
    }

    private String simplifyLocation(String location) {
        // Take first token / city-ish part; never full address detail beyond given field
        String[] parts = location.split(",");
        return parts[0].trim().length() > 100 ? parts[0].trim().substring(0, 100) : parts[0].trim();
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
