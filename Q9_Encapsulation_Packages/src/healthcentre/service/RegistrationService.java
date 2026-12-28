package healthcentre.service;

import healthcentre.model.Doctor;
import healthcentre.model.Patient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RegistrationService {
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Map<String, Doctor> doctors = new LinkedHashMap<>();

    public void addPatient(Patient patient) {
        if (patients.containsKey(patient.getId())) {
            throw new IllegalStateException("Patient ID " + patient.getId() + " is already registered");
        }
        patients.put(patient.getId(), patient);
    }

    public void addDoctor(Doctor doctor) {
        if (doctors.containsKey(doctor.getId())) {
            throw new IllegalStateException("Doctor ID " + doctor.getId() + " is already registered");
        }
        doctors.put(doctor.getId(), doctor);
    }

    public Patient findPatient(String id) {
        Patient patient = patients.get(id);
        if (patient == null) {
            throw new IllegalArgumentException("No patient with ID " + id);
        }
        return patient;
    }

    public Doctor findDoctor(String id) {
        Doctor doctor = doctors.get(id);
        if (doctor == null) {
            throw new IllegalArgumentException("No doctor with ID " + id);
        }
        return doctor;
    }

    public List<Patient> getPatients() { return new ArrayList<>(patients.values()); }
}
