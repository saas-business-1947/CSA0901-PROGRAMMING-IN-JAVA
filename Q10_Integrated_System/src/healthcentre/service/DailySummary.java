package healthcentre.service;

import healthcentre.model.Appointment;
import healthcentre.model.AppointmentStatus;
import healthcentre.model.Bill;
import healthcentre.model.Patient;
import healthcentre.model.TokenStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

public class DailySummary {
    private final RegistrationService registration;
    private final AppointmentService appointments;
    private final QueueService queue;
    private final BillingService billing;

    public DailySummary(RegistrationService registration, AppointmentService appointments,
                        QueueService queue, BillingService billing) {
        this.registration = registration;
        this.appointments = appointments;
        this.queue = queue;
        this.billing = billing;
    }

    public String build(LocalDate day) {
        Map<String, Integer> byCategory = new TreeMap<>();
        for (Patient p : registration.getPatients()) {
            byCategory.merge(p.getCategory(), 1, Integer::sum);
        }
        int cancelled = 0;
        int tele = 0;
        for (Appointment a : appointments.getAppointments()) {
            if (a.getStatus() == AppointmentStatus.CANCELLED) {
                cancelled++;
            }
            if (!a.isInPerson()) {
                tele++;
            }
        }
        BigDecimal billed = BigDecimal.ZERO;
        BigDecimal collected = BigDecimal.ZERO;
        int subsidised = 0;
        for (Bill b : billing.getBills()) {
            billed = billed.add(b.getAmount());
            collected = collected.add(b.getPaid());
            if (b.getPolicyName().equals(SubsidisedFeePolicy.NAME)) {
                subsidised++;
            }
        }
        return "Daily summary " + day + "\n"
                + "  Registered   : " + registration.getPatients().size() + " " + byCategory + "\n"
                + "  Appointments : " + appointments.getAppointments().size() + " booked (" + tele + " tele), "
                + cancelled + " cancelled\n"
                + "  Tokens       : " + queue.count(TokenStatus.SERVED) + " served, "
                + queue.count(TokenStatus.WAITING) + " waiting, " + queue.count(TokenStatus.LEFT) + " left\n"
                + "  Billing      : " + billing.getBills().size() + " bills (" + subsidised + " subsidised), billed " + billed
                + ", collected " + collected + ", outstanding " + billed.subtract(collected);
    }
}
