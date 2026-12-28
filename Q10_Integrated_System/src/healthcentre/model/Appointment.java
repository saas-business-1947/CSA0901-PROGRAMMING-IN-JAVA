package healthcentre.model;

import java.time.LocalDateTime;

public class Appointment {
    private final int number;
    private final AppointmentPatient patient;
    private final Doctor doctor;
    private final LocalDateTime start;
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    public Appointment(int number, AppointmentPatient patient, Doctor doctor, LocalDateTime start) {
        this.number = number;
        this.patient = Validate.present(patient, "Patient");
        this.doctor = Validate.present(doctor, "Doctor");
        this.start = Validate.present(start, "Start time");
    }

    public int getNumber() { return number; }
    public AppointmentPatient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return start.plusMinutes(doctor.getSlotMinutes()); }
    public AppointmentStatus getStatus() { return status; }

    /** In-person patients check in at the desk and wait for a token. */
    public boolean isInPerson() { return true; }

    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        return status != AppointmentStatus.CANCELLED && from.isBefore(getEnd()) && to.isAfter(start);
    }

    public void markArrived() { move(AppointmentStatus.BOOKED, AppointmentStatus.ARRIVED); }
    public void complete() {
        move(isInPerson() ? AppointmentStatus.ARRIVED : AppointmentStatus.BOOKED, AppointmentStatus.COMPLETED);
    }
    /** The patient checked in but went away before being called. */
    public void abandon() { move(AppointmentStatus.ARRIVED, AppointmentStatus.CANCELLED); }
    public void cancel() { move(AppointmentStatus.BOOKED, AppointmentStatus.CANCELLED); }

    private void move(AppointmentStatus from, AppointmentStatus to) {
        if (status != from) {
            throw new IllegalStateException("Appointment " + number + " is " + status + ", cannot become " + to);
        }
        status = to;
    }

    @Override
    public String toString() {
        return "Appointment " + number + ": " + patient.getName() + " with " + doctor.getName()
                + " at " + start + " " + status;
    }
}
