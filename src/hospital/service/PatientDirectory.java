package hospital.service;

import hospital.model.Patient;

/**
 * In-memory array-backed patient directory implementing PatientRepository.
 */
public class PatientDirectory implements PatientRepository {
    private Patient[] patients;
    private int patientCount;

    public PatientDirectory(int capacity) {
        this.patients = new Patient[capacity];
        this.patientCount = 0;
    }

    public PatientDirectory(Patient[] initialPatients, int capacity) {
        this(Math.max(capacity, initialPatients != null ? initialPatients.length : 10));
        if (initialPatients != null) {
            for (int i = 0; i < initialPatients.length; i++) {
                if (initialPatients[i] != null) {
                    addPatient(initialPatients[i]);
                }
            }
        }
    }

    @Override
    public Patient findPatient(String patientId) {
        if (patientId == null) return null;
        for (int i = 0; i < patientCount; i++) {
            if (patients[i] != null && patients[i].getUserId().equalsIgnoreCase(patientId.trim())) {
                return patients[i];
            }
        }
        return null;
    }

    @Override
    public boolean addPatient(Patient patient) {
        if (patient == null || patientCount >= patients.length) return false;
        if (findPatient(patient.getUserId()) != null) return false;
        patients[patientCount] = patient;
        patientCount++;
        return true;
    }

    @Override
    public Patient[] getPatients() {
        return patients;
    }

    @Override
    public int getPatientCount() {
        return patientCount;
    }
}
