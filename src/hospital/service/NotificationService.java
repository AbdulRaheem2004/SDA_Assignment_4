package hospital.service;

import hospital.model.Appointment;
import hospital.model.Patient;

/**
 * Abstraction for dispatching appointment notifications (DIP).
 */
public interface NotificationService {
    void notifyConfirmation(Patient patient, Appointment appointment);
    void notifyCancellation(Patient patient, Appointment appointment);
    String getLastDispatchSummary();
}
