package healthcentre.model;

/** One registration at the front desk. */
public abstract class Patient implements QueueEligible, Notifiable {
    public static final int SENIOR_AGE = 60;
    private static final int SENIOR_POINTS = 20;

    private final String id;
    private final String name;
    private int age;
    private String phone;

    protected Patient(String id, String name, int age, String phone) {
        this.id = Validate.text(id, "Patient ID");
        this.name = Validate.text(name, "Patient name");
        setAge(age);
        setPhone(phone);
    }

    public abstract String getCategory();

    /** True for patients who may only join the queue through a booked appointment. */
    public boolean needsBooking() { return false; }

    @Override
    public int calculatePriority() { return isSenior() ? SENIOR_POINTS : 0; }

    public final boolean isSenior() { return age >= SENIOR_AGE; }

    public final String getId() { return id; }
    public final String getName() { return name; }
    public final int getAge() { return age; }
    @Override public final String getPhone() { return phone; }

    public final void setAge(int age) {
        this.age = Validate.range(age, 0, 120, "Age");
    }

    public final void setPhone(String phone) {
        String value = Validate.text(phone, "Phone");
        if (!value.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Phone " + value + " is not a 10-digit number");
        }
        this.phone = value;
    }

    @Override
    public final boolean equals(Object other) {
        return other instanceof Patient && id.equals(((Patient) other).id);
    }

    @Override
    public final int hashCode() { return id.hashCode(); }

    @Override
    public String toString() { return id + " " + name + " (" + getCategory() + ", " + age + ")"; }
}
