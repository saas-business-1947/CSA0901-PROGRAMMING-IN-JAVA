package healthcentre.test;

import healthcentre.model.Appointment;
import healthcentre.model.AppointmentPatient;
import healthcentre.model.Bill;
import healthcentre.model.Doctor;
import healthcentre.model.EmergencyPatient;
import healthcentre.model.Patient;
import healthcentre.model.WalkInPatient;
import healthcentre.service.AppointmentService;
import healthcentre.service.BillingService;
import healthcentre.service.EmergencyFeePolicy;
import healthcentre.service.QueueService;
import healthcentre.service.SeniorFeePolicy;
import healthcentre.service.StandardFeePolicy;
import healthcentre.service.SubsidisedFeePolicy;
import healthcentre.service.SubsidyRegister;
import healthcentre.service.TokenCounter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

/** Tele-consultation and subsidised fee. CoreTest covers everything that existed before. */
public class ExtensionTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 4);
    private static final LocalDateTime NINE = TODAY.atTime(9, 0);
    private static final String PHONE = "9000000001";
    private static final String LINK = "https://meet.example/a1";

    private static final Doctor D1 = doctor("D1", "250.00");
    private static final Doctor D2 = doctor("D2", "99.99");

    public static void main(String[] args) {
        Check c = new Check();
        tele(c);
        subsidy(c);
        c.finish("ExtensionTest");
    }

    private static Doctor doctor(String id, String fee) {
        return new Doctor(id, "Dr. " + id, "General", new BigDecimal(fee),
                LocalTime.of(9, 0), LocalTime.of(10, 0), 15);
    }

    private static AppointmentPatient booker(String id, int age) {
        return new AppointmentPatient(id, "A " + id, age, PHONE);
    }

    private static BillingService billing(SubsidyRegister register) {
        return new BillingService(Arrays.asList(new SubsidisedFeePolicy(register),
                new EmergencyFeePolicy(), new SeniorFeePolicy(), new StandardFeePolicy()));
    }

    private static void tele(Check c) {
        AppointmentService service = new AppointmentService(TODAY);
        QueueService queue = new QueueService(TODAY, new TokenCounter("TBM"));
        BillingService billing = billing(new SubsidyRegister());
        Appointment tele = service.bookTele(booker("P1", 30), D1, NINE, LINK);
        c.equal("T1", "tele-consultation booked", "BOOKED", tele.getStatus());
        c.rejected("T2", "in-person booking on the same slot", "already booked",
                () -> service.book(booker("P2", 30), D1, NINE));
        c.rejected("T3", "patient in person elsewhere at that time", "already has an appointment",
                () -> service.book(booker("P1", 30), D2, NINE));
        c.equal("T4", "next free slot skips the tele booking", NINE.plusMinutes(15), service.nextAvailable(D1, NINE));
        c.rejected("T5", "blank call link", "Call link is blank",
                () -> service.bookTele(booker("P2", 30), D1, NINE.plusMinutes(15), " "));
        c.rejected("T6", "call link without https", "must start with https",
                () -> service.bookTele(booker("P2", 30), D1, NINE.plusMinutes(15), "http://meet.example/a2"));
        c.equal("T7", "failed bookings leave the slot free", NINE.plusMinutes(15), service.nextAvailable(D1, NINE));
        c.rejected("T8", "tele patient asks for a token", "no token needed", () -> queue.checkIn(tele));
        c.rejected("T9", "bill before the call is completed", "is not completed", () -> billing.createBill(tele));
        tele.complete();
        c.equal("T10", "completed call billed at the doctor's fee", "250.00", billing.createBill(tele).getAmount());
        c.rejected("T11", "same call billed twice", "already billed", () -> billing.createBill(tele));
        Appointment desk = service.book(booker("P3", 30), D1, NINE.plusMinutes(30));
        c.rejected("T12", "in-person appointment billed as tele", "must be billed by token",
                () -> billing.createBill(desk));
        c.rejected("T13", "in-person appointment completed without arrival", "cannot become COMPLETED",
                desk::complete);
        Appointment later = service.bookTele(booker("P4", 30), D1, NINE.plusMinutes(45), LINK);
        later.cancel();
        c.rejected("T14", "completing a cancelled call", "cannot become COMPLETED", later::complete);
    }

    private static void subsidy(Check c) {
        SubsidyRegister register = new SubsidyRegister();
        BillingService billing = billing(register);
        QueueService queue = new QueueService(TODAY, new TokenCounter("TBM"));
        Patient holder = new WalkInPatient("P1", "W P1", 30, PHONE);
        Patient senior = new WalkInPatient("P2", "W P2", 72, PHONE);
        Patient urgent = new EmergencyPatient("P3", "E P3", 40, PHONE, 3);
        c.rejected("S1", "card with 5 digits", "is not SUB followed by 6 digits", () -> register.grant(holder, "SUB12345"));
        c.equal("S2", "not eligible after the rejected card", false, register.isEligible(holder));
        register.grant(holder, "SUB100001");
        c.rejected("S3", "same card for a second patient", "belongs to another patient",
                () -> register.grant(senior, "SUB100001"));
        register.grant(senior, "SUB100002");
        register.grant(urgent, "SUB100003");
        c.equal("S4", "half of 250.00", "125.00", visit(queue, billing, holder, D1).getAmount());
        c.equal("S5", "half of 99.99 = 49.995, rounded half up", "50.00", visit(queue, billing, holder, D2).getAmount());
        c.equal("S6", "senior with a card: subsidy only, no stacking", "125.00",
                visit(queue, billing, senior, D1).getAmount());
        c.equal("S7", "emergency with a card: no surcharge", "125.00", visit(queue, billing, urgent, D1).getAmount());

        Bill before = visit(queue, billing, holder, D1);
        register.withdraw(holder);
        c.equal("S8", "bill already issued keeps its amount", "125.00", before.getAmount());
        c.equal("S9", "next bill after withdrawal is standard", "250.00",
                visit(queue, billing, holder, D1).getAmount());

        AppointmentService service = new AppointmentService(TODAY);
        AppointmentPatient caller = booker("P5", 30);
        register.grant(caller, "SUB100005");
        Appointment tele = service.bookTele(caller, D1, NINE, LINK);
        tele.complete();
        c.equal("S10", "both new features together", "125.00", billing.createBill(tele).getAmount());
    }

    private static Bill visit(QueueService queue, BillingService billing, Patient patient, Doctor doctor) {
        queue.issueToken(patient, doctor);
        return billing.createBill(queue.callNext(doctor));
    }
}
