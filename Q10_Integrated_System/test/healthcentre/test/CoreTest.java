package healthcentre.test;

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
import healthcentre.service.EmergencyFeePolicy;
import healthcentre.service.QueueService;
import healthcentre.service.RegistrationService;
import healthcentre.service.SeniorFeePolicy;
import healthcentre.service.StandardFeePolicy;
import healthcentre.service.TokenCounter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

public class CoreTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 4);
    private static final String PHONE = "9000000001";

    public static void main(String[] args) {
        Check c = new Check();
        patients(c);
        appointments(c);
        queue(c);
        billing(c);
        c.finish("CoreTest");
    }

    private static Patient walkIn(String id, int age) { return new WalkInPatient(id, "W " + id, age, PHONE); }

    private static AppointmentPatient booker(String id, int age) {
        return new AppointmentPatient(id, "A " + id, age, PHONE);
    }

    private static Doctor doctor(String id, String fee, String from, String to, int minutes) {
        return new Doctor(id, "Dr. " + id, "General", new BigDecimal(fee),
                LocalTime.parse(from), LocalTime.parse(to), minutes);
    }

    private static LocalDateTime at(String time) { return TODAY.atTime(LocalTime.parse(time)); }

    private static void patients(Check c) {
        c.equal("P1", "age 0 accepted (lower boundary)", 0, walkIn("P1", 0).getAge());
        c.equal("P2", "age 120 accepted (upper boundary)", 120, walkIn("P1", 120).getAge());
        c.rejected("P3", "age -1", "outside 0-120", () -> walkIn("P1", -1));
        c.rejected("P4", "age 121", "outside 0-120", () -> walkIn("P1", 121));
        c.rejected("P5", "blank patient ID", "Patient ID is blank", () -> walkIn("  ", 30));
        c.rejected("P6", "phone with 9 digits", "not a 10-digit number",
                () -> new WalkInPatient("P1", "X", 30, "900000000"));
        c.equal("P7", "age 59 is not a senior", 0, walkIn("P1", 59).calculatePriority());
        c.equal("P8", "age 60 is a senior", 20, walkIn("P1", 60).calculatePriority());
        Patient kept = walkIn("P1", 30);
        c.rejected("P9", "setAge(200) on a valid patient", "outside 0-120", () -> kept.setAge(200));
        c.equal("P10", "age unchanged after the rejected update", 30, kept.getAge());
        RegistrationService register = new RegistrationService();
        register.addPatient(walkIn("P1", 30));
        c.rejected("P11", "same patient ID registered twice", "already registered",
                () -> register.addPatient(booker("P1", 44)));
    }

    private static void appointments(Check c) {
        c.rejected("A1", "doctor with a negative fee", "is not allowed",
                () -> doctor("D1", "-0.01", "09:00", "10:00", 15));
        Doctor d1 = doctor("D1", "250.00", "09:00", "10:00", 15);
        Doctor d2 = doctor("D2", "300.00", "09:00", "15:00", 30);
        LocalTime[] copy = d1.getSlotTimes();
        copy[0] = LocalTime.MIDNIGHT;
        c.equal("A2", "editing the returned slot array has no effect", "09:00", d1.getSlotTimes()[0]);

        AppointmentService service = new AppointmentService(TODAY);
        AppointmentPatient p1 = booker("P1", 30);
        AppointmentPatient p2 = booker("P2", 30);
        Appointment first = service.book(p1, d1, at("09:00"));
        c.equal("A3", "first slot booked", "BOOKED", first.getStatus());
        c.rejected("A4", "same doctor, same time", "already booked", () -> service.book(p2, d1, at("09:00")));
        c.rejected("A5", "same patient, overlapping time, other doctor", "already has an appointment",
                () -> service.book(p1, d2, at("09:00")));
        c.equal("A6", "next slot starts when the first one ends", "BOOKED",
                service.book(p2, d1, at("09:15")).getStatus());
        c.equal("A7", "last slot of the day", "BOOKED", service.book(p2, d1, at("09:45")).getStatus());
        c.rejected("A8", "slot at closing time", "no slot starting at", () -> service.book(p2, d1, at("10:00")));
        c.rejected("A9", "time between two slots", "no slot starting at", () -> service.book(p2, d1, at("09:20")));
        c.rejected("A10", "slot inside lunch", "no slot starting at", () -> service.book(p2, d2, at("13:00")));
        c.rejected("A11", "yesterday", "in the past", () -> service.book(p2, d1, at("09:30").minusDays(1)));
        c.equal("A12", "next free slot skips booked ones", at("09:30"), service.nextAvailable(d1, at("09:00")));
        service.book(p1, d1, at("09:30"));
        c.equal("A13", "fully booked day", null, service.nextAvailable(d1, at("09:00")));
        first.cancel();
        c.equal("A14", "cancelled slot is free again", at("09:00"), service.nextAvailable(d1, at("09:00")));
        c.rejected("A15", "cancelling twice", "cannot become CANCELLED", first::cancel);
    }

    private static void queue(Check c) {
        Doctor d1 = doctor("D1", "250.00", "09:00", "10:00", 15);
        AppointmentService service = new AppointmentService(TODAY);
        QueueService queue = new QueueService(TODAY, new TokenCounter("TBM"));
        c.equal("Q1", "empty queue", null, queue.callNext(d1));

        queue.issueToken(walkIn("P1", 30), d1);
        Appointment booked = service.book(booker("P2", 30), d1, at("09:00"));
        queue.checkIn(booked);
        queue.issueToken(walkIn("P3", 60), d1);
        queue.issueToken(new EmergencyPatient("P4", "E P4", 30, PHONE, 1), d1);
        queue.issueToken(walkIn("P5", 75), d1);
        Token gone = queue.issueToken(new EmergencyPatient("P6", "E P6", 30, PHONE, 3), d1);
        gone.markLeft();
        c.rejected("Q2", "second token while still waiting", "already waiting",
                () -> queue.issueToken(walkIn("P1", 30), d1));
        c.rejected("Q3", "check-in repeated", "cannot become ARRIVED", () -> queue.checkIn(booked));
        c.rejected("Q4", "appointment patient asks for a walk-in token", "must check in",
                () -> queue.issueToken(booker("P7", 30), d1));
        Appointment tomorrow = service.book(booker("P8", 30), d1, at("09:00").plusDays(1));
        c.rejected("Q5", "check-in on the wrong day", "not today", () -> queue.checkIn(tomorrow));

        StringBuilder order = new StringBuilder();
        for (Token t = queue.callNext(d1); t != null; t = queue.callNext(d1)) {
            order.append(t.getPatient().getId()).append(' ');
        }
        c.equal("Q6", "emergency, seniors in token order, booked, walk-in", "P4 P3 P5 P2 P1", order.toString().trim());
        c.equal("Q7", "served appointment is completed", "COMPLETED", booked.getStatus());
        QueueService other = new QueueService(TODAY, new TokenCounter("AVD"));
        c.equal("Q8", "second branch has its own numbering", "AVD-001",
                other.issueToken(walkIn("P9", 30), d1).getLabel());
        Appointment dropped = service.book(booker("P10", 30), d1, at("09:15"));
        queue.checkIn(dropped).markLeft();
        c.equal("Q9", "leaving the queue cancels the appointment", "CANCELLED", dropped.getStatus());
    }

    private static void billing(Check c) {
        BillingService billing = new BillingService(Arrays.asList(
                new EmergencyFeePolicy(), new SeniorFeePolicy(), new StandardFeePolicy()));
        Doctor d1 = doctor("D1", "250.00", "09:00", "10:00", 15);
        Doctor odd = doctor("D2", "99.99", "09:00", "10:00", 15);
        Doctor free = doctor("D3", "0", "09:00", "10:00", 15);
        QueueService queue = new QueueService(TODAY, new TokenCounter("TBM"));

        Token waiting = queue.issueToken(walkIn("P1", 30), d1);
        c.rejected("B1", "bill before consultation", "has not been served", () -> billing.createBill(waiting));
        queue.callNext(d1);
        Bill standard = billing.createBill(waiting);
        c.equal("B2", "standard fee", "250.00", standard.getAmount());
        c.rejected("B3", "second bill for the same visit", "already billed", () -> billing.createBill(waiting));

        queue.issueToken(walkIn("P2", 60), odd);
        c.equal("B4", "senior: 80% of 99.99 = 79.992, rounded", "79.99",
                billing.createBill(queue.callNext(odd)).getAmount());
        queue.issueToken(new EmergencyPatient("P3", "E P3", 70, PHONE, 2), d1);
        c.equal("B5", "emergency surcharge, senior or not", "450.00",
                billing.createBill(queue.callNext(d1)).getAmount());
        queue.issueToken(walkIn("P4", 30), free);
        c.equal("B6", "zero fee is allowed and already settled", "PAID",
                billing.createBill(queue.callNext(free)).getStatus());

        standard.pay(new BigDecimal("100.00"));
        c.equal("B7", "part payment", "PARTIAL", standard.getStatus());
        c.rejected("B8", "paying 0.01 more than the amount due", "amount due is 150.00",
                () -> standard.pay(new BigDecimal("150.01")));
        c.rejected("B9", "paying zero", "amount due is 150.00", () -> standard.pay(BigDecimal.ZERO));
        standard.pay(new BigDecimal("150.00"));
        c.equal("B10", "paying the exact amount due", "PAID", standard.getStatus());
    }
}
