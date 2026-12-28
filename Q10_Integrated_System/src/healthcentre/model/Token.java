package healthcentre.model;

public class Token {
    private final String branchCode;
    private final int number;
    private final Patient patient;
    private final Doctor doctor;
    private final Appointment appointment;      // null for walk-in and emergency patients
    private TokenStatus status = TokenStatus.WAITING;

    public Token(String branchCode, int number, Patient patient, Doctor doctor) {
        this(branchCode, number, Validate.present(patient, "Patient"), doctor, null);
    }

    public Token(String branchCode, int number, Appointment appointment) {
        this(branchCode, number, Validate.present(appointment, "Appointment").getPatient(),
                appointment.getDoctor(), appointment);
    }

    private Token(String branchCode, int number, Patient patient, Doctor doctor, Appointment appointment) {
        this.branchCode = Validate.text(branchCode, "Branch code");
        this.number = number;
        this.patient = patient;
        this.doctor = Validate.present(doctor, "Doctor");
        this.appointment = appointment;
    }

    public int getNumber() { return number; }
    public String getLabel() { return String.format("%s-%03d", branchCode, number); }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public TokenStatus getStatus() { return status; }

    public void markServed() {
        requireWaiting();
        if (appointment != null) {
            appointment.complete();
        }
        status = TokenStatus.SERVED;
    }

    public void markLeft() {
        requireWaiting();
        if (appointment != null) {
            appointment.abandon();
        }
        status = TokenStatus.LEFT;
    }

    private void requireWaiting() {
        if (status != TokenStatus.WAITING) {
            throw new IllegalStateException("Token " + getLabel() + " is already " + status);
        }
    }
}
