package healthcentre.model;

public class EmergencyPatient extends Patient {
    private int severity;

    public EmergencyPatient(String id, String name, int age, String phone, int severity) {
        super(id, name, age, phone);
        setSeverity(severity);
    }

    @Override public String getCategory() { return "Emergency"; }
    @Override public int calculatePriority() { return 100 + 10 * severity; }

    public final int getSeverity() { return severity; }

    /** Severity can change while the patient waits, so the priority is worked out on every call. */
    public final void setSeverity(int severity) {
        this.severity = Validate.range(severity, 1, 3, "Severity");
    }
}
