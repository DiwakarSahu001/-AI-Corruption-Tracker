package com.corruptiontracker.complaint.service;

import com.corruptiontracker.complaint.dto.*;
import com.corruptiontracker.complaint.entity.Complaint;
import com.corruptiontracker.complaint.enums.ComplaintCategory;
import com.corruptiontracker.complaint.enums.ComplaintPriority;
import com.corruptiontracker.complaint.enums.ComplaintStatus;
import com.corruptiontracker.complaint.event.ComplaintEventPublisher;
import com.corruptiontracker.complaint.event.ComplaintEventType;
import com.corruptiontracker.complaint.exception.ComplaintNotFoundException;
import com.corruptiontracker.complaint.exception.InvalidStatusTransitionException;
import com.corruptiontracker.complaint.exception.UnauthorizedComplaintAccessException;
import com.corruptiontracker.complaint.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Year;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComplaintService {

    private final ComplaintRepository repository;
    private final ComplaintEventPublisher eventPublisher;

    private static final Map<ComplaintStatus, Set<ComplaintStatus>> ALLOWED_TRANSITIONS = Map.of(
            ComplaintStatus.SUBMITTED, EnumSet.of(ComplaintStatus.UNDER_REVIEW, ComplaintStatus.REJECTED),
            ComplaintStatus.UNDER_REVIEW, EnumSet.of(ComplaintStatus.ASSIGNED, ComplaintStatus.REJECTED),
            ComplaintStatus.ASSIGNED, EnumSet.of(ComplaintStatus.INVESTIGATION_IN_PROGRESS, ComplaintStatus.REJECTED),
            ComplaintStatus.INVESTIGATION_IN_PROGRESS, EnumSet.of(ComplaintStatus.RESOLVED, ComplaintStatus.REJECTED),
            ComplaintStatus.RESOLVED, EnumSet.of(ComplaintStatus.CLOSED),
            ComplaintStatus.REJECTED, EnumSet.of(ComplaintStatus.CLOSED),
            ComplaintStatus.CLOSED, EnumSet.noneOf(ComplaintStatus.class)
    );

    @Transactional
    public ComplaintResponse create(UUID complainantUserId, ComplaintCreateRequest req) {
        String number = generateComplaintNumber();
        Complaint complaint = Complaint.builder()
                .complaintNumber(number)
                .complainantUserId(complainantUserId)
                .title(req.getTitle().trim())
                .description(req.getDescription().trim())
                .category(req.getCategory())
                .priority(req.getPriority())
                .status(ComplaintStatus.SUBMITTED)
                .location(req.getLocation().trim())
                .incidentDate(req.getIncidentDate())
                .build();
        complaint = repository.save(complaint);
        log.info("Complaint created: {} by user {}", number, complainantUserId);

        eventPublisher.publish(ComplaintEventType.COMPLAINT_CREATED, complaint, currentCorrelationId());
        return toResponse(complaint);
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintResponse> getMyComplaints(UUID userId, int page, int size) {
        size = clampSize(size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return toPage(repository.findByComplainantUserId(userId, pageable));
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getMyComplaint(UUID userId, UUID id) {
        Complaint c = repository.findByIdAndComplainantUserId(id, userId)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found"));
        return toResponse(c);
    }

    @Cacheable(value = "complaints", key = "#id")
    @Transactional(readOnly = true)
    public ComplaintResponse getById(UUID id, UUID currentUserId, String role) {
        Complaint c = repository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found"));

        if ("USER".equals(role) && !c.getComplainantUserId().equals(currentUserId)) {
            throw new UnauthorizedComplaintAccessException("You cannot access this complaint");
        }
        if ("INVESTIGATOR".equals(role) && (c.getAssignedInvestigatorId() == null || !c.getAssignedInvestigatorId().equals(currentUserId))) {
            throw new UnauthorizedComplaintAccessException("You cannot access this complaint");
        }
        return toResponse(c);
    }

    @CacheEvict(value = "complaints", key = "#id")
    @Transactional
    public ComplaintResponse updateMyComplaint(UUID userId, UUID id, ComplaintUpdateRequest req) {
        Complaint c = repository.findByIdAndComplainantUserId(id, userId)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found"));

        if (c.getStatus() != ComplaintStatus.SUBMITTED && c.getStatus() != ComplaintStatus.UNDER_REVIEW) {
            throw new UnauthorizedComplaintAccessException("Complaint can no longer be edited");
        }

        if (req.getTitle() != null) c.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) c.setDescription(req.getDescription().trim());
        if (req.getCategory() != null) c.setCategory(req.getCategory());
        if (req.getPriority() != null) c.setPriority(req.getPriority());
        if (req.getLocation() != null) c.setLocation(req.getLocation().trim());
        if (req.getIncidentDate() != null) c.setIncidentDate(req.getIncidentDate());

        c = repository.save(c);
        eventPublisher.publish(ComplaintEventType.COMPLAINT_UPDATED, c, currentCorrelationId());
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintResponse> search(ComplaintStatus status, ComplaintCategory category,
                                                  ComplaintPriority priority, String search,
                                                  int page, int size) {
        size = clampSize(size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return toPage(repository.search(status, category, priority, search, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintResponse> getAssigned(UUID investigatorId, int page, int size) {
        size = clampSize(size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return toPage(repository.findByAssignedInvestigatorId(investigatorId, pageable));
    }

    @CacheEvict(value = "complaints", key = "#id")
    @Transactional
    public ComplaintResponse updateStatus(UUID id, ComplaintStatus newStatus, String role) {
        Complaint c = repository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found"));

        if (!"ADMIN".equals(role) && !"INVESTIGATOR".equals(role)) {
            throw new UnauthorizedComplaintAccessException("Only ADMIN or INVESTIGATOR can change status");
        }

        Set<ComplaintStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(c.getStatus(), EnumSet.noneOf(ComplaintStatus.class));
        if (!allowed.contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot transition from " + c.getStatus() + " to " + newStatus);
        }

        c.setStatus(newStatus);
        c = repository.save(c);
        log.info("Complaint {} status changed to {}", c.getComplaintNumber(), newStatus);

        ComplaintEventType eventType = switch (newStatus) {
            case RESOLVED -> ComplaintEventType.COMPLAINT_RESOLVED;
            case REJECTED -> ComplaintEventType.COMPLAINT_REJECTED;
            case CLOSED -> ComplaintEventType.COMPLAINT_CLOSED;
            default -> ComplaintEventType.COMPLAINT_STATUS_CHANGED;
        };
        eventPublisher.publish(eventType, c, currentCorrelationId());
        return toResponse(c);
    }

    @CacheEvict(value = "complaints", key = "#id")
    @Transactional
    public ComplaintResponse assign(UUID id, UUID investigatorId) {
        Complaint c = repository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found"));

        c.setAssignedInvestigatorId(investigatorId);
        if (c.getStatus() == ComplaintStatus.SUBMITTED || c.getStatus() == ComplaintStatus.UNDER_REVIEW) {
            c.setStatus(ComplaintStatus.ASSIGNED);
        }
        c = repository.save(c);
        log.info("Complaint {} assigned to investigator {}", c.getComplaintNumber(), investigatorId);

        eventPublisher.publish(ComplaintEventType.COMPLAINT_ASSIGNED, c, currentCorrelationId());
        return toResponse(c);
    }

    private String currentCorrelationId() {
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                String cid = attrs.getRequest().getHeader("X-Correlation-ID");
                if (cid != null && !cid.isBlank()) return cid;
            }
        } catch (Exception ignored) {}
        return UUID.randomUUID().toString();
    }

    private String generateComplaintNumber() {
        String year = String.valueOf(Year.now().getValue());
        String prefix = "CT-" + year + "-";
        long count = repository.countByComplaintNumberStartingWith(prefix) + 1;
        return prefix + String.format("%06d", count);
    }

    private int clampSize(int size) {
        return Math.min(Math.max(size, 1), 100);
    }

    private PageResponse<ComplaintResponse> toPage(Page<Complaint> page) {
        return PageResponse.<ComplaintResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private ComplaintResponse toResponse(Complaint c) {
        return ComplaintResponse.builder()
                .id(c.getId())
                .complaintNumber(c.getComplaintNumber())
                .complainantUserId(c.getComplainantUserId())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .priority(c.getPriority())
                .status(c.getStatus())
                .location(c.getLocation())
                .incidentDate(c.getIncidentDate())
                .assignedInvestigatorId(c.getAssignedInvestigatorId())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
