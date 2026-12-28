import java.time.LocalTime;

abstract class Patient {
    private final String id;
    private final String name;
    private final int age;

    protected Patient(String id, String name, int age) {
        System.out.println("  1. Patient constructor");
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public boolean isSenior() { return age >= 60; }

    /** Points every patient gets, whatever the category. */
    public int calculatePriority() { return isSenior() ? 20 : 0; }

    public abstract String getCategory();

    public String describe() {
        return id + " " + name + " [" + getCategory() + "] priority " + calculatePriority();
    }
}

class WalkInPatient extends Patient {
    private final LocalTime arrival;

    WalkInPatient(String id, String name, int age, LocalTime arrival) {
        super(id, name, age);
        System.out.println("  2. WalkInPatient constructor");
        this.arrival = arrival;
    }

    @Override public String getCategory() { return "Walk-in"; }
    @Override public String describe() { return super.describe() + ", arrived " + arrival; }
}

class AppointmentPatient extends Patient {
    private final String phone;                 // needed to confirm or change a booking

    AppointmentPatient(String id, String name, int age, String phone) {
        super(id, name, age);
        System.out.println("  2. AppointmentPatient constructor");
        this.phone = phone;
    }

    @Override public String getCategory() { return "Appointment"; }
    @Override public int calculatePriority() { return super.calculatePriority() + 10; }
    @Override public String describe() { return super.describe() + ", phone " + phone; }
}

class EmergencyPatient extends Patient {
    private final int severity;

    EmergencyPatient(String id, String name, int age, int severity) {
        super(id, name, age);
        System.out.println("  2. EmergencyPatient constructor");
        this.severity = severity;
    }

    @Override public String getCategory() { return "Emergency"; }
    @Override public int calculatePriority() { return 100 + 10 * severity; }
    @Override public String describe() { return super.describe() + ", severity " + severity; }
}

public class HierarchyDemo {
    public static void main(String[] args) {
        System.out.println("new WalkInPatient:");
        Patient a = new WalkInPatient("P101", "Meena Sundaram", 34, LocalTime.of(9, 5));
        System.out.println("new AppointmentPatient:");
        Patient b = new AppointmentPatient("P102", "Kasim Rahman", 67, "9000000001");
        System.out.println("new EmergencyPatient:");
        Patient c = new EmergencyPatient("P103", "Ravi Shankar", 52, 3);

        System.out.println();
        System.out.println(a.describe());
        System.out.println(b.describe());
        System.out.println(c.describe());
    }
}
