package hospital.service;

import hospital.model.Patient;

/**
 * Abstraction for patient lookup and registration (DIP).
 */
public interface PatientRepository {
    Patient findPatient(String patientId);
    boolean addPatient(Patient patient);
    Patient[] getPatients();
    int getPatientCount();
}
