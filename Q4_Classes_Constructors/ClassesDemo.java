import java.math.BigDecimal;
import java.time.LocalDateTime;

class Patient {
    private final String id;
    private final String name;
    private int age;
    private String phone;

    Patient(String id, String name, int age, String phone) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID is blank");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name is blank");
        }
        this.id = id.trim();
        this.name = name.trim();
        setAge(age);
        this.phone = phone;
    }

    /** For a patient who has no phone number. */
    Patient(String id, String name, int age) {
        this(id, name, age, "not given");
    }

    final void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age " + age + " is outside 0-120");
        }
        this.age = age;
    }

    String getId() { return id; }
    String getName() { return name; }

    @Override
    public String toString() {
        return id + " " + name + ", age " + age + ", phone " + phone;
    }
}

class EmergencyPatient extends Patient {
    private final int severity;

    EmergencyPatient(String id, String name, int age, int severity) {
        super(id, name, age);
        if (severity < 1 || severity > 3) {
            throw new IllegalArgumentException("Severity " + severity + " is outside 1-3");
        }
        this.severity = severity;
    }

    @Override
    public String toString() {
        return super.toString() + ", severity " + severity;
    }
}

class Doctor {
    static final BigDecimal DEFAULT_FEE = new BigDecimal("250.00");

    private final String id;
    private final String name;
    private final String specialisation;
    private final BigDecimal fee;

    Doctor(String id, String name, String specialisation, BigDecimal fee) {
        if (fee == null || fee.signum() < 0) {
            throw new IllegalArgumentException("Fee " + fee + " is not allowed");
        }
        this.id = id;
        this.name = name;
        this.specialisation = specialisation;
        this.fee = fee;
    }

    /** General physician who charges the standard fee. */
    Doctor(String id, String name) {
        this(id, name, "General", DEFAULT_FEE);
    }

    BigDecimal getFee() { return fee; }

    @Override
    public String toString() {
        return id + " " + name + " (" + specialisation + "), fee " + fee;
    }
}

class Appointment {
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime start;

    Appointment(Patient patient, Doctor doctor, LocalDateTime start) {
        if (patient == null || doctor == null || start == null) {
            throw new IllegalArgumentException("Appointment needs a patient, a doctor and a time");
        }
        this.patient = patient;
        this.doctor = doctor;
        this.start = start;
    }

    Patient getPatient() { return patient; }
    Doctor getDoctor() { return doctor; }

    @Override
    public String toString() {
        return patient.getName() + " with " + doctor + " at " + start;
    }
}

class Bill {
    private final int number;
    private final Patient patient;
    private final BigDecimal amount;
    private BigDecimal paid = BigDecimal.ZERO;

    Bill(int number, Patient patient, BigDecimal amount) {
        if (patient == null || amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Bill needs a patient and an amount of zero or more");
        }
        this.number = number;
        this.patient = patient;
        this.amount = amount;
    }

    /** Bill for a kept appointment: the amount comes from the doctor's fee. */
    Bill(int number, Appointment appointment) {
        this(number, appointment.getPatient(), appointment.getDoctor().getFee());
    }

    void pay(BigDecimal sum) {
        if (sum == null || sum.signum() <= 0 || sum.compareTo(getDue()) > 0) {
            throw new IllegalArgumentException("Payment " + sum + " rejected, amount due is " + getDue());
        }
        paid = paid.add(sum);
    }

    BigDecimal getDue() { return amount.subtract(paid); }

    @Override
    public String toString() {
        return "Bill " + number + " for " + patient.getName() + ": amount " + amount + ", due " + getDue();
    }
}

public class ClassesDemo {
    public static void main(String[] args) {
        Patient meena = new Patient("P101", "Meena Sundaram", 34, "9000000001");
        Patient kasim = new Patient("P102", "Kasim Rahman", 67);
        Patient ravi = new EmergencyPatient("P103", "Ravi Shankar", 52, 3);
        Doctor anitha = new Doctor("D01", "Dr. Anitha");
        Doctor susan = new Doctor("D03", "Dr. Susan", "Cardiology", new BigDecimal("600.00"));

        System.out.println(meena);
        System.out.println(kasim);
        System.out.println(ravi);
        System.out.println(anitha);

        Appointment visit = new Appointment(meena, susan, LocalDateTime.of(2027, 1, 4, 9, 30));
        System.out.println(visit);
        Bill bill = new Bill(1, visit);
        bill.pay(new BigDecimal("400.00"));
        System.out.println(bill);

        System.out.println();
        System.out.println("Attempts to create or reach an invalid state:");
        tryIt("blank ID          ", () -> new Patient("  ", "No Id", 20));
        tryIt("age 121           ", () -> new Patient("P104", "Old Record", 121));
        tryIt("severity 4        ", () -> new EmergencyPatient("P105", "Wrong Level", 30, 4));
        tryIt("negative fee      ", () -> new Doctor("D09", "Dr. X", "ENT", new BigDecimal("-1")));
        tryIt("no doctor         ", () -> new Appointment(kasim, null, LocalDateTime.of(2027, 1, 4, 10, 0)));
        tryIt("paying 300 of 200 ", () -> bill.pay(new BigDecimal("300.00")));
        System.out.println("After the rejected payment: " + bill);
    }

    static void tryIt(String label, Runnable action) {
        try {
            action.run();
            System.out.println(label + " accepted");
        } catch (IllegalArgumentException e) {
            System.out.println(label + " rejected: " + e.getMessage());
        }
    }
}
