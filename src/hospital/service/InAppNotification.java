package hospital.service;

import hospital.model.Appointment;
import hospital.model.Patient;

/**
 * In-app portal notification channel added via polymorphism without modifying
 * NotificationDispatcher or AppointmentMgr (OCP).
 */
public class InAppNotification extends NotificationChannel implements NotificationSender {
    private String portalName;
    private int retentionDays;

    public InAppNotification(String portalName, String templateVersion) {
        super("InApp", "IN_APP_PORTAL", 2);
        this.portalName = portalName;
        this.retentionDays = 30;
        setTemplateVersion(templateVersion);
    }

    @Override
    public String resolveRecipient(Patient patient) {
        return patient != null ? patient.getPatientNumber() : "";
    }

    @Override
    public boolean send(String recipient, String subject, String body) {
        if (!isEnabled() || recipient == null || recipient.length() == 0) return false;
        System.out.println("[InApp alert for " + recipient + " @ " + portalName + "] " + subject + ": " + body);
        return true;
    }

    @Override
    public String formatConfirmation(Appointment appointment) {
        return "Portal alert: Appointment " + appointment.getAppointmentId()
                + " confirmed for " + appointment.getScheduledAt()
                + " (QR: " + appointment.getQrToken() + ").";
    }

    @Override
    public String formatCancellation(Appointment appointment) {
        return "Portal alert: Appointment " + appointment.getAppointmentId() + " cancelled.";
    }

    public String getPortalName() { return portalName; }
    public void setPortalName(String portalName) { this.portalName = portalName; }
    public int getRetentionDays() { return retentionDays; }
    public void setRetentionDays(int retentionDays) { this.retentionDays = retentionDays; }
}
