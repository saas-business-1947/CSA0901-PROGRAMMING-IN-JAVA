package healthcentre.model;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class Doctor {
    private final String id;
    private final String name;
    private final String specialisation;
    private final int slotMinutes;
    private final LocalTime[] slotTimes;
    private BigDecimal fee;

    public Doctor(String id, String name, String specialisation, BigDecimal fee,
                  LocalTime start, LocalTime end, int slotMinutes) {
        this.id = Validate.text(id, "Doctor ID");
        this.name = Validate.text(name, "Doctor name");
        this.specialisation = Validate.text(specialisation, "Specialisation");
        setFee(fee);
        Validate.present(start, "Start time");
        Validate.present(end, "End time");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Working hours " + start + "-" + end + " are not in order");
        }
        this.slotMinutes = Validate.range(slotMinutes, 5, 60, "Slot length");
        this.slotTimes = buildSlots(start, end, slotMinutes);
    }

    /** Only whole slots count: a consultation must finish by closing time. */
    private static LocalTime[] buildSlots(LocalTime start, LocalTime end, int minutes) {
        int count = (int) (ChronoUnit.MINUTES.between(start, end) / minutes);
        LocalTime[] times = new LocalTime[count];
        for (int i = 0; i < count; i++) {
            times[i] = start.plusMinutes((long) i * minutes);
        }
        return times;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialisation() { return specialisation; }
    public BigDecimal getFee() { return fee; }
    public int getSlotMinutes() { return slotMinutes; }

    /** A copy, so a caller cannot edit the doctor's schedule through the array. */
    public LocalTime[] getSlotTimes() { return slotTimes.clone(); }

    public final void setFee(BigDecimal fee) {
        this.fee = Validate.notNegative(fee, "Consultation fee");
    }

    @Override
    public String toString() { return id + " " + name + " (" + specialisation + ")"; }
}
