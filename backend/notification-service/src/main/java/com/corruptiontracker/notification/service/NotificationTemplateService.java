package com.corruptiontracker.notification.service;

import com.corruptiontracker.notification.dto.ComplaintEventPayload;
import com.corruptiontracker.notification.enums.NotificationType;
import org.springframework.stereotype.Service;

@Service
public class NotificationTemplateService {

    public record Template(String title, String message) {}

    public Template forEvent(NotificationType type, ComplaintEventPayload p) {
        String num = p.getComplaintNumber() != null ? p.getComplaintNumber() : "N/A";
        return switch (type) {
            case COMPLAINT_CREATED -> new Template(
                    "Complaint Submitted Successfully",
                    "Your complaint " + num + " has been submitted successfully.");
            case COMPLAINT_STATUS_CHANGED -> new Template(
                    "Complaint Status Updated",
                    "Your complaint " + num + " is now " + (p.getStatus() != null ? p.getStatus() : "updated") + ".");
            case COMPLAINT_ASSIGNED -> new Template(
                    "Complaint Assigned",
                    "Your complaint " + num + " has been assigned for investigation.");
            case COMPLAINT_RESOLVED -> new Template(
                    "Complaint Resolved",
                    "Your complaint " + num + " has been resolved.");
            case COMPLAINT_REJECTED -> new Template(
                    "Complaint Rejected",
                    "Your complaint " + num + " has been rejected.");
            case COMPLAINT_CLOSED -> new Template(
                    "Complaint Closed",
                    "Your complaint " + num + " has been closed.");
        };
    }

    public Template forInvestigator(ComplaintEventPayload p) {
        String num = p.getComplaintNumber() != null ? p.getComplaintNumber() : "N/A";
        return new Template(
                "New Complaint Assigned",
                "A complaint has been assigned to you: " + num + ".");
    }
}
