package healthcentre.service;

import healthcentre.model.Appointment;
import healthcentre.model.AppointmentPatient;
import healthcentre.model.Doctor;
import healthcentre.model.TeleAppointment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentService {
    private static final LocalTime LUNCH_START = LocalTime.of(13, 0);
    private static final LocalTime LUNCH_END = LocalTime.of(14, 0);

    private final LocalDate today;
    private final List<Appointment> appointments = new ArrayList<>();

    public AppointmentService(LocalDate today) { this.today = today; }

    public Appointment book(AppointmentPatient patient, Doctor doctor, LocalDateTime start) {
        checkBookable(patient, doctor, start);
        Appointment appointment = new Appointment(appointments.size() + 1, patient, doctor, start);
        appointments.add(appointment);
        return appointment;
    }

    public TeleAppointment bookTele(AppointmentPatient patient, Doctor doctor, LocalDateTime start, String callLink) {
        checkBookable(patient, doctor, start);
        TeleAppointment appointment =
                new TeleAppointment(appointments.size() + 1, patient, doctor, start, callLink);
        appointments.add(appointment);
        return appointment;
    }

    private void checkBookable(AppointmentPatient patient, Doctor doctor, LocalDateTime start) {
        if (start.toLocalDate().isBefore(today)) {
            throw new IllegalArgumentException("Date " + start.toLocalDate() + " is in the past");
        }
        if (!isSlotStart(doctor, start.toLocalTime())) {
            throw new IllegalArgumentException(doctor.getName() + " has no slot starting at " + start.toLocalTime());
        }
        LocalDateTime end = start.plusMinutes(doctor.getSlotMinutes());
        for (Appointment a : appointments) {
            if (!a.overlaps(start, end)) {
                continue;
            }
            if (a.getDoctor() == doctor) {
                throw new IllegalStateException(doctor.getName() + " is already booked at " + start);
            }
            if (a.getPatient().equals(patient)) {
                throw new IllegalStateException(patient.getName() + " already has an appointment at " + a.getStart());
            }
        }
    }

    /** Earliest free slot on the given day at or after the given time, or null when there is none. */
    public LocalDateTime nextAvailable(Doctor doctor, LocalDateTime earliest) {
        if (earliest.toLocalDate().isBefore(today)) {
            throw new IllegalArgumentException("Date " + earliest.toLocalDate() + " is in the past");
        }
        for (LocalTime time : doctor.getSlotTimes()) {
            LocalDateTime start = earliest.toLocalDate().atTime(time);
            if (start.isBefore(earliest) || isLunch(doctor, time)) {
                continue;
            }
            if (isFree(doctor, start)) {
                return start;
            }
        }
        return null;
    }

    private boolean isFree(Doctor doctor, LocalDateTime start) {
        LocalDateTime end = start.plusMinutes(doctor.getSlotMinutes());
        for (Appointment a : appointments) {
            if (a.getDoctor() == doctor && a.overlaps(start, end)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSlotStart(Doctor doctor, LocalTime time) {
        for (LocalTime slot : doctor.getSlotTimes()) {
            if (slot.equals(time)) {
                return !isLunch(doctor, time);
            }
        }
        return false;
    }

    private static boolean isLunch(Doctor doctor, LocalTime time) {
        return time.isBefore(LUNCH_END) && time.plusMinutes(doctor.getSlotMinutes()).isAfter(LUNCH_START);
    }

    public Appointment find(int number) {
        if (number < 1 || number > appointments.size()) {
            throw new IllegalArgumentException("No appointment with number " + number);
        }
        return appointments.get(number - 1);
    }

    public List<Appointment> getAppointments() { return new ArrayList<>(appointments); }
}
