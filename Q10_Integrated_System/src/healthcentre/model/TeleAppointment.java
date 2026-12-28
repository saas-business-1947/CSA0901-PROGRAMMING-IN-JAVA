package healthcentre.model;

import java.time.LocalDateTime;

/** A consultation by video call. It uses the doctor's slot but the patient never joins the desk queue. */
public class TeleAppointment extends Appointment {
    private final String callLink;

    public TeleAppointment(int number, AppointmentPatient patient, Doctor doctor,
                           LocalDateTime start, String callLink) {
        super(number, patient, doctor, start);
        String link = Validate.text(callLink, "Call link");
        if (!link.startsWith("https://")) {
            throw new IllegalArgumentException("Call link must start with https://");
        }
        this.callLink = link;
    }

    @Override public boolean isInPerson() { return false; }

    public String getCallLink() { return callLink; }

    @Override
    public String toString() { return "Tele-" + super.toString() + ", " + callLink; }
}
