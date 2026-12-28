package healthcentre.app;

import healthcentre.model.Appointment;
import healthcentre.model.AppointmentPatient;
import healthcentre.model.Bill;
import healthcentre.model.Doctor;
import healthcentre.model.EmergencyPatient;
import healthcentre.model.Patient;
import healthcentre.model.Token;
import healthcentre.model.WalkInPatient;
import healthcentre.service.AppointmentService;
import healthcentre.service.BillingService;
import healthcentre.service.DailySummary;
import healthcentre.service.EmergencyFeePolicy;
import healthcentre.service.QueueService;
import healthcentre.service.RegistrationService;
import healthcentre.service.SeniorFeePolicy;
import healthcentre.service.StandardFeePolicy;
import healthcentre.service.SubsidisedFeePolicy;
import healthcentre.service.SubsidyRegister;
import healthcentre.service.TokenCounter;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

/** Turns one line of text into one call on the services and returns the reply to print. */
class CommandRunner {
    private final LocalDate today;
    private final RegistrationService registration = new RegistrationService();
    private final AppointmentService appointments;
    private final QueueService queue;
    private final BillingService billing;
    private final SubsidyRegister subsidies = new SubsidyRegister();

    CommandRunner(LocalDate today, String branchCode) {
        this.today = today;
        this.appointments = new AppointmentService(today);
        this.queue = new QueueService(today, new TokenCounter(branchCode));
        this.billing = new BillingService(Arrays.asList(
                new SubsidisedFeePolicy(subsidies), new EmergencyFeePolicy(), new SeniorFeePolicy(),
                new StandardFeePolicy()));
    }

    String run(String line) {
        String[] f = line.split(",");
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].trim();
        }
        try {
            return dispatch(f);
        } catch (ArrayIndexOutOfBoundsException e) {
            return "REJECTED: too few fields";
        } catch (NumberFormatException e) {
            return "REJECTED: not a number";
        } catch (DateTimeException e) {
            return "REJECTED: not a valid date or time";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "REJECTED: " + e.getMessage();
        }
    }

    private String dispatch(String[] f) {
        switch (f[0].toUpperCase()) {
            case "DOCTOR":
                Doctor doctor = new Doctor(f[1], f[2], f[3], new BigDecimal(f[4]),
                        LocalTime.parse(f[5]), LocalTime.parse(f[6]), Integer.parseInt(f[7]));
                registration.addDoctor(doctor);
                return "added " + doctor + ", " + doctor.getSlotTimes().length + " slots";
            case "PATIENT":
                Patient patient = readPatient(f);
                registration.addPatient(patient);
                return "registered " + patient;
            case "BOOK":
                return appointments.book(bookingPatient(f[1]), registration.findDoctor(f[2]),
                        LocalDateTime.parse(f[3])).toString();
            case "BOOKNEXT":
                LocalDateTime slot = appointments.nextAvailable(registration.findDoctor(f[2]), LocalDateTime.parse(f[3]));
                if (slot == null) {
                    return "no slot available: try another day or doctor";
                }
                return appointments.book(bookingPatient(f[1]), registration.findDoctor(f[2]), slot).toString();
            case "BOOKTELE":
                return appointments.bookTele(bookingPatient(f[1]), registration.findDoctor(f[2]),
                        LocalDateTime.parse(f[3]), f[4]).toString();
            case "TELEDONE":
                Appointment call = appointments.find(Integer.parseInt(f[1]));
                if (call.isInPerson()) {
                    return "REJECTED: appointment " + f[1] + " is in person, use NEXT";
                }
                call.complete();
                return call.toString();
            case "BILLTELE":
                return billing.createBill(appointments.find(Integer.parseInt(f[1]))).toString();
            case "SUBSIDY":
                subsidies.grant(registration.findPatient(f[1]), f[2]);
                return "subsidy card " + f[2] + " recorded for " + registration.findPatient(f[1]).getName();
            case "CANCEL":
                appointments.find(Integer.parseInt(f[1])).cancel();
                return "appointment " + f[1] + " cancelled";
            case "CHECKIN":
                return describe(queue.checkIn(appointments.find(Integer.parseInt(f[1]))));
            case "TOKEN":
                return describe(queue.issueToken(registration.findPatient(f[1]), registration.findDoctor(f[2])));
            case "LEAVE":
                queue.find(Integer.parseInt(f[1])).markLeft();
                return "token " + f[1] + " removed from the queue";
            case "NEXT":
                Token next = queue.callNext(registration.findDoctor(f[1]));
                return next == null ? "nobody is waiting" : "call " + describe(next);
            case "BILL":
                return billing.createBill(queue.find(Integer.parseInt(f[1]))).toString();
            case "PAY":
                Bill bill = billing.find(Integer.parseInt(f[1]));
                bill.pay(new BigDecimal(f[2]));
                return bill.toString();
            case "SUMMARY":
                return new DailySummary(registration, appointments, queue, billing).build(today);
            default:
                return "REJECTED: unknown command " + f[0];
        }
    }

    private static Patient readPatient(String[] f) {
        int age = Integer.parseInt(f[4]);
        switch (f[1].toUpperCase()) {
            case "WALKIN":
                return new WalkInPatient(f[2], f[3], age, f[5]);
            case "APPOINTMENT":
                return new AppointmentPatient(f[2], f[3], age, f[5]);
            case "EMERGENCY":
                return new EmergencyPatient(f[2], f[3], age, f[5], Integer.parseInt(f[6]));
            default:
                throw new IllegalArgumentException("Unknown patient category " + f[1]);
        }
    }

    private AppointmentPatient bookingPatient(String id) {
        Patient patient = registration.findPatient(id);
        if (!(patient instanceof AppointmentPatient)) {
            throw new IllegalStateException(patient.getName() + " is not registered as an appointment patient");
        }
        return (AppointmentPatient) patient;
    }

    private static String describe(Token t) {
        return "token " + t.getLabel() + " " + t.getPatient() + " for " + t.getDoctor().getName()
                + ", priority " + t.getPatient().calculatePriority();
    }
}
