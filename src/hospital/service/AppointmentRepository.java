package hospital.service;

import hospital.model.Appointment;

/**
 * Persistence abstraction for appointment records (DIP).
 */
public interface AppointmentRepository {
    boolean saveAppointment(Appointment appointment);
    boolean confirmBooking(Appointment appointment);
    Appointment findAppointment(String appointmentId);
    Appointment findByQr(String token);
    Appointment[] getAppointments();
    int getAppointmentCount();
}
