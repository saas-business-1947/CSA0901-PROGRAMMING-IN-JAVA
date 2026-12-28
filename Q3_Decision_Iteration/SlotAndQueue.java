import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalTime;
import java.util.Scanner;

/** Java version of the two algorithms in pseudocode.txt. */
public class SlotAndQueue {

    static final LocalTime LUNCH_START = LocalTime.of(13, 0);
    static final LocalTime LUNCH_END = LocalTime.of(14, 0);
    static final int MAX_PRIORITY = 130;

    static int allocateNextSlot(LocalTime[] slotTimes, boolean[] booked,
                                int slotMinutes, LocalTime earliest) {
        for (int i = 0; i < slotTimes.length; i++) {
            if (slotTimes[i].isBefore(earliest)) {
                continue;
            }
            if (slotTimes[i].isBefore(LUNCH_END) && slotTimes[i].plusMinutes(slotMinutes).isAfter(LUNCH_START)) {
                continue;
            }
            if (!booked[i]) {
                booked[i] = true;
                return i;
            }
        }
        return -1;
    }

    static int selectNextPatient(int[] priority, boolean[] waiting) {
        int best = -1;
        for (int i = 0; i < priority.length; i++) {
            if (!waiting[i]) {
                continue;
            }
            if (best == -1 || priority[i] > priority[best]) {
                best = i;
            }
            if (priority[best] == MAX_PRIORITY) {
                break;
            }
        }
        if (best != -1) {
            waiting[best] = false;
        }
        return best;
    }

    static int priorityOf(String category, int age, int severity) {
        int seniorPoints = age >= 60 ? 20 : 0;
        switch (category) {
            case "EMERGENCY":
                return 100 + 10 * severity;
            case "APPOINTMENT":
                return 10 + seniorPoints;
            case "WALKIN":
                return seniorPoints;
            default:
                throw new IllegalArgumentException("Unknown category " + category);
        }
    }

    public static void main(String[] args) throws FileNotFoundException {
        System.out.println("--- (a) Next available slot ---");
        try (Scanner in = new Scanner(new File("slots.txt"))) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (line.startsWith("#")) {
                    continue;
                }
                runSlotCase(line);
            }
        }
        System.out.println();
        System.out.println("--- (b) Next patient ---");
        runQueue();
    }

    static void runSlotCase(String line) {
        String[] parts = line.split("\\|");
        String[] request = parts[0].trim().split(" ");
        LocalTime earliest = LocalTime.parse(request[0]);
        int slotMinutes = Integer.parseInt(request[1]);
        String slotText = parts.length > 1 ? parts[1].trim() : "";
        String[] items = slotText.isEmpty() ? new String[0] : slotText.split(" +");
        LocalTime[] times = new LocalTime[items.length];
        boolean[] booked = new boolean[items.length];
        for (int i = 0; i < items.length; i++) {
            times[i] = LocalTime.parse(items[i].substring(0, 5));
            booked[i] = items[i].endsWith("B");
        }
        int index = allocateNextSlot(times, booked, slotMinutes, earliest);
        System.out.println(line + "\n   -> " + (index == -1 ? "no slot available" : "allocated " + times[index]));
    }

    static void runQueue() throws FileNotFoundException {
        String[] label = new String[20];
        int[] priorities = new int[20];
        int count = 0;
        try (Scanner in = new Scanner(new File("queue.txt"))) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split(" ");
                label[count] = f[0] + " age " + f[1];
                priorities[count] = priorityOf(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]));
                count++;
            }
        }
        int[] priority = new int[count];
        boolean[] waiting = new boolean[count];
        for (int i = 0; i < count; i++) {
            priority[i] = priorities[i];
            waiting[i] = true;
        }
        int next = selectNextPatient(priority, waiting);
        while (next != -1) {
            System.out.printf("call token %d  priority %3d  %s%n", next + 1, priority[next], label[next]);
            next = selectNextPatient(priority, waiting);
        }
        System.out.println("nobody is waiting");
    }
}
