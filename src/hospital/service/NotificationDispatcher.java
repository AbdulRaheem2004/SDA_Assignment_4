package hospital.service;

import hospital.model.Appointment;
import hospital.model.Patient;

/**
 * Dispatches appointment confirmation and cancellation messages across channels (SRP).
 */
public class NotificationDispatcher implements NotificationService {
    private NotificationChannel[] channels;
    private String lastDispatchSummary;

    public NotificationDispatcher(NotificationChannel[] channels) {
        this.channels = channels;
        this.lastDispatchSummary = "";
    }

    public void notifyConfirmation(Patient patient, Appointment appointment) {
        if (patient == null || appointment == null || channels == null) return;
        StringBuilder summary = new StringBuilder();
        for (int i = 0; i < channels.length; i++) {
            NotificationChannel channel = channels[i];
            if (channel != null && channel.isEnabled()) {
                String destination = channel.getChannelName().equals("SMS")
                        ? patient.getPhone() : patient.getEmail();
                boolean sent = channel.send(destination, "Appointment confirmed",
                        channel.formatConfirmation(appointment));
                if (sent) {
                    summary.append(channel.getChannelName()).append("->").append(destination).append("; ");
                }
            }
        }
        lastDispatchSummary = summary.toString().trim();
    }

    public void notifyCancellation(Patient patient, Appointment appointment) {
        if (patient == null || appointment == null || channels == null) return;
        StringBuilder summary = new StringBuilder();
        for (int i = 0; i < channels.length; i++) {
            NotificationChannel channel = channels[i];
            if (channel != null && channel.isEnabled()) {
                String destination = channel.getChannelName().equals("SMS")
                        ? patient.getPhone() : patient.getEmail();
                boolean sent = channel.send(destination, "Appointment cancelled",
                        channel.formatCancellation(appointment));
                if (sent) {
                    summary.append(channel.getChannelName()).append("->").append(destination).append("; ");
                }
            }
        }
        lastDispatchSummary = summary.toString().trim();
    }

    public NotificationChannel[] getChannels() { return channels; }
    public void setChannels(NotificationChannel[] channels) { this.channels = channels; }
    public String getLastDispatchSummary() { return lastDispatchSummary; }
}
