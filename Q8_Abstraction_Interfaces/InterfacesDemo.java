import java.math.BigDecimal;

interface QueueEligible {
    int calculatePriority();

    /** Static: belongs to the rule itself and needs no object. */
    static QueueEligible higher(QueueEligible first, QueueEligible second) {
        return second.calculatePriority() > first.calculatePriority() ? second : first;
    }
}

interface Notifiable {
    String getContact();

    /** Default: every implementer sends the same format and may still override it. */
    default String notificationFor(String message) {
        return "SMS to " + getContact() + ": " + message;
    }
}

interface Payable {
    BigDecimal getAmountDue();

    void pay(BigDecimal amount);

    default boolean isSettled() {
        return getAmountDue().signum() == 0;
    }
}

abstract class Patient implements QueueEligible, Notifiable {
    private final String name;
    private final int age;
    private final String phone;

    protected Patient(String name, int age, String phone) {
        this.name = name;
        this.age = age;
        this.phone = phone;
    }

    public abstract String getCategory();

    @Override public int calculatePriority() { return age >= 60 ? 20 : 0; }
    @Override public String getContact() { return phone; }
    public String getName() { return name; }
}

class WalkInPatient extends Patient {
    WalkInPatient(String name, int age, String phone) { super(name, age, phone); }

    @Override public String getCategory() { return "Walk-in"; }
}

class EmergencyPatient extends Patient {
    private final int severity;

    EmergencyPatient(String name, int age, String relativePhone, int severity) {
        super(name, age, relativePhone);
        this.severity = severity;
    }

    @Override public String getCategory() { return "Emergency"; }
    @Override public int calculatePriority() { return 100 + 10 * severity; }

    @Override
    public String notificationFor(String message) {
        return "CALL " + getContact() + " (relative): " + message;
    }
}

class Bill implements Payable {
    private BigDecimal due;

    Bill(BigDecimal amount) { due = amount; }

    @Override public BigDecimal getAmountDue() { return due; }

    @Override
    public void pay(BigDecimal amount) {
        if (amount.signum() <= 0 || amount.compareTo(due) > 0) {
            throw new IllegalArgumentException("Payment must be between 0 and " + due);
        }
        due = due.subtract(amount);
    }
}

public class InterfacesDemo {
    public static void main(String[] args) {
        Patient meena = new WalkInPatient("Meena", 34, "9000000001");
        Patient ravi = new EmergencyPatient("Ravi", 52, "9000000002", 3);

        QueueEligible next = QueueEligible.higher(meena, ravi);
        System.out.println("Seen first: " + ((Patient) next).getName());

        Notifiable[] contacts = {meena, ravi};
        for (Notifiable n : contacts) {
            System.out.println(n.notificationFor("please come to room 2"));
        }

        Payable bill = new Bill(new BigDecimal("250.00"));
        bill.pay(new BigDecimal("100.00"));
        System.out.println("Due " + bill.getAmountDue() + ", settled: " + bill.isSettled());
        bill.pay(new BigDecimal("150.00"));
        System.out.println("Due " + bill.getAmountDue() + ", settled: " + bill.isSettled());
    }
}
