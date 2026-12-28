import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

abstract class Patient {
    private final String id;
    private final int age;

    Patient(String id, int age) {
        this.id = id;
        this.age = age;
    }

    public final String getId() { return id; }              // final: no subclass may change identity
    public final boolean isSenior() { return age >= 60; }

    /** Default rule: seniors get 20% off. */
    public BigDecimal calculateFee(BigDecimal baseFee) {
        BigDecimal rate = isSenior() ? new BigDecimal("0.80") : BigDecimal.ONE;
        return baseFee.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    /** Overload: same name, extra parameter. The compiler picks it from the argument list. */
    public BigDecimal calculateFee(BigDecimal baseFee, BigDecimal labCharge) {
        return calculateFee(baseFee).add(labCharge);
    }

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Patient)) {
            return false;
        }
        return id.equals(((Patient) other).id);
    }

    @Override
    public final int hashCode() { return id.hashCode(); }

    @Override
    public String toString() { return id + " " + getClass().getSimpleName(); }
}

class WalkInPatient extends Patient {
    WalkInPatient(String id, int age) { super(id, age); }
}

class AppointmentPatient extends Patient {
    AppointmentPatient(String id, int age) { super(id, age); }
}

class EmergencyPatient extends Patient {
    private static final BigDecimal SURCHARGE = new BigDecimal("200.00");

    EmergencyPatient(String id, int age) { super(id, age); }

    @Override
    public BigDecimal calculateFee(BigDecimal baseFee) {
        return baseFee.add(SURCHARGE).setScale(2, RoundingMode.HALF_UP);
    }
}

public class PolymorphismDemo {
    public static void main(String[] args) {
        BigDecimal base = new BigDecimal("250.00");
        BigDecimal lab = new BigDecimal("120.00");
        Patient[] today = {
            new WalkInPatient("P101", 34),
            new AppointmentPatient("P102", 67),
            new EmergencyPatient("P103", 70)
        };

        System.out.println("--- Parent-type array, base fee 250.00 ---");
        for (Patient p : today) {
            System.out.println(p + ": fee " + p.calculateFee(base)
                    + ", fee with lab charge " + p.calculateFee(base, lab));
        }

        System.out.println();
        System.out.println("--- equals and hashCode ---");
        Patient sameId = new WalkInPatient("P101", 34);
        System.out.println("same object (==)       : " + (today[0] == sameId));
        System.out.println("same patient (equals)  : " + today[0].equals(sameId));
        System.out.println("hash codes match       : " + (today[0].hashCode() == sameId.hashCode()));
        Set<Patient> register = new HashSet<>();
        register.add(today[0]);
        System.out.println("second P101 added      : " + register.add(sameId));
        System.out.println("patients in register   : " + register.size());
    }
}
