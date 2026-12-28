package healthcentre.model;

public class AppointmentPatient extends Patient {
    private static final int BOOKING_POINTS = 10;

    public AppointmentPatient(String id, String name, int age, String phone) {
        super(id, name, age, phone);
    }

    @Override public String getCategory() { return "Appointment"; }
    @Override public boolean needsBooking() { return true; }
    @Override public int calculatePriority() { return super.calculatePriority() + BOOKING_POINTS; }
}
