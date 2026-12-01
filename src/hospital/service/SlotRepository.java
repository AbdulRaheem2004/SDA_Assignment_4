package hospital.service;

import hospital.model.Doctor;
import hospital.model.TimeSlot;

/**
 * Abstraction for doctor and time-slot lookup and reservation operations (DIP).
 */
public interface SlotRepository {
    TimeSlot[] searchSlots(String specialty, String location, String date);
    TimeSlot[] searchSlots(String specialty);
    boolean reserveSlot(String slotId, String patientId);
    void releaseSlot(String slotId);
    boolean swapSlots(String oldSlotId, String newSlotId, String appointmentId);
    boolean updateDoctorSchedule(String doctorId, String hours, String blackoutDate);
    TimeSlot findSlot(String slotId);
    Doctor findDoctor(String doctorId);
    TimeSlot[] getSlots();
    Doctor[] getDoctors();
}
