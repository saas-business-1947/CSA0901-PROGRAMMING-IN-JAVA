import java.lang.ref.WeakReference;

class Patient {
    private static int registeredCount = 0;     // one copy, shared by every Patient

    private final String name;                  // one copy per object

    Patient(String name) {
        this.name = name;
        registeredCount++;
    }

    static int getRegisteredCount() {
        return registeredCount;                 // cannot use name here: there is no "this"
    }

    String getName() { return name; }
}

class StaticTokenCounter {
    private static int last = 0;

    private StaticTokenCounter() { }

    static int next() { return ++last; }
}

/** Alternative for more than one branch: every branch owns its own counter and prefix. */
class BranchTokenCounter {
    private final String branchCode;
    private int last = 0;

    BranchTokenCounter(String branchCode) { this.branchCode = branchCode; }

    synchronized String next() {
        last++;
        return String.format("%s-%03d", branchCode, last);
    }
}

public class StaticDemo {
    public static void main(String[] args) {
        System.out.println("--- Class-level count ---");
        System.out.println("before: " + Patient.getRegisteredCount());
        Patient first = new Patient("Meena");
        Patient second = new Patient("Kasim");
        System.out.println("after two registrations: " + Patient.getRegisteredCount());

        System.out.println();
        System.out.println("--- Two branches, one static counter ---");
        for (int i = 0; i < 3; i++) {
            System.out.println("Tambaram gets " + StaticTokenCounter.next()
                    + ", Avadi gets " + StaticTokenCounter.next());
        }

        System.out.println();
        System.out.println("--- Two branches, one counter object each ---");
        BranchTokenCounter tambaram = new BranchTokenCounter("TBM");
        BranchTokenCounter avadi = new BranchTokenCounter("AVD");
        for (int i = 0; i < 3; i++) {
            System.out.println("Tambaram gets " + tambaram.next() + ", Avadi gets " + avadi.next());
        }

        System.out.println();
        System.out.println("--- References and lifetime ---");
        Patient alias = first;
        System.out.println("alias == first: " + (alias == first));
        WeakReference<Patient> watch = new WeakReference<>(first);

        first = null;
        System.gc();
        System.out.println("first = null, alias still set : "
                + (watch.get() == null ? "collected" : "reachable (" + watch.get().getName() + ")"));

        alias = null;
        for (int i = 0; i < 20 && watch.get() != null; i++) {
            System.gc();                        // a request only, the JVM may ignore it
        }
        System.out.println("alias = null as well         : "
                + (watch.get() == null ? "collected" : "eligible, not collected yet"));
        System.out.println("registered count is still    : " + Patient.getRegisteredCount());
        System.out.println("second is still reachable    : " + second.getName());
    }
}
