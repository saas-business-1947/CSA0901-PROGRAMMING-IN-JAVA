import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

enum PaymentStatus { PENDING, PARTIAL, PAID }

public class DataRepresentation {

    public static void main(String[] args) throws FileNotFoundException {
        String file = args.length > 0 ? args[0] : "patients.txt";
        System.out.println("--- Validation and type conversion ---");
        try (Scanner in = new Scanner(new File(file))) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                System.out.println(line);
                System.out.println("   -> " + check(line));
            }
        }
        showArrays();
        showPrecisionRisk();
        showOverflowRisk();
    }

    /** Converts one text row to typed values. Returns the typed row or the reason for rejecting it. */
    static String check(String line) {
        String[] f = line.split(",");
        if (f.length != 6) {
            return "REJECTED: expected 6 fields, found " + f.length;
        }
        String id = f[0].trim();
        if (id.isEmpty()) {
            return "REJECTED: patient ID is blank";
        }
        try {
            int age = Integer.parseInt(f[2].trim());
            if (age < 0 || age > 120) {
                return "REJECTED: age " + age + " is outside 0-120";
            }
            LocalDateTime when = LocalDateTime.parse(f[3].trim());
            BigDecimal fee = new BigDecimal(f[4].trim());
            if (fee.signum() < 0) {
                return "REJECTED: fee " + fee + " is negative";
            }
            PaymentStatus status = PaymentStatus.valueOf(f[5].trim());
            return "OK: age=" + age + ", when=" + when + ", fee=" + fee + ", status=" + status;
        } catch (NumberFormatException e) {
            return "REJECTED: not a number (" + e.getMessage() + ")";
        } catch (DateTimeParseException e) {
            return "REJECTED: not a valid date/time (" + e.getParsedString() + ")";
        } catch (IllegalArgumentException e) {
            return "REJECTED: unknown payment status " + f[5].trim();
        }
    }

    static void showArrays() {
        String[] doctors = {
            "D01 Dr. Anitha (General)", "D02 Dr. Vikram (Paediatrics)", "D03 Dr. Susan (Cardiology)"
        };

        // slots[d][s] holds a patient ID, or null when the slot is free.
        // Rows differ in length because the doctors work different hours.
        String[][] slots = {
            {"P101", null, "P110", null, null, "P114"},
            {"P102", "P111", null},
            {null, "P112", "P113", null}
        };

        // waiting[d] holds the token numbers waiting for doctor d, in arrival order.
        int[][] waiting = {
            {1, 4, 5, 9},
            {},
            {2, 7}
        };

        System.out.println();
        System.out.println("--- Jagged arrays ---");
        for (int d = 0; d < doctors.length; d++) {
            int free = 0;
            for (String patientId : slots[d]) {
                if (patientId == null) {
                    free++;
                }
            }
            System.out.println(doctors[d] + ": " + slots[d].length + " slots, " + free
                    + " free, " + waiting[d].length + " waiting");
        }
    }

    static void showPrecisionRisk() {
        double d = 0;
        BigDecimal b = BigDecimal.ZERO;
        for (int i = 0; i < 1000; i++) {
            d += 250.10;
            b = b.add(new BigDecimal("250.10"));
        }
        System.out.println();
        System.out.println("--- Precision: 1000 fees of 250.10 ---");
        System.out.println("double     : " + d);
        System.out.println("BigDecimal : " + b);
    }

    static void showOverflowRisk() {
        LocalDate day = LocalDate.of(2027, 1, 4);
        int datePart = day.getYear() * 10000 + day.getMonthValue() * 100 + day.getDayOfMonth();
        int wrong = datePart * 1000 + 7;
        long right = datePart * 1000L + 7;
        System.out.println();
        System.out.println("--- Overflow: token number built as yyyyMMdd followed by a 3-digit sequence ---");
        System.out.println("int        : " + wrong);
        System.out.println("long       : " + right);
        System.out.println("int limit  : " + Integer.MAX_VALUE);
    }
}
