package healthcentre.service;

import healthcentre.model.Appointment;
import healthcentre.model.Doctor;
import healthcentre.model.Patient;
import healthcentre.model.QueueEligible;
import healthcentre.model.Token;
import healthcentre.model.TokenStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class QueueService {
    private final LocalDate today;
    private final TokenCounter counter;
    private final List<Token> tokens = new ArrayList<>();       // in arrival order

    public QueueService(LocalDate today, TokenCounter counter) {
        this.today = today;
        this.counter = counter;
    }

    /** Token for a walk-in or emergency patient. */
    public Token issueToken(Patient patient, Doctor doctor) {
        if (patient.needsBooking()) {
            throw new IllegalStateException(patient.getName() + " must check in with an appointment number");
        }
        for (Token t : tokens) {
            if (t.getStatus() == TokenStatus.WAITING && t.getPatient().equals(patient)) {
                throw new IllegalStateException(patient.getName() + " is already waiting with token " + t.getLabel());
            }
        }
        return add(new Token(counter.getBranchCode(), counter.next(), patient, doctor));
    }

    /** Token for a patient who has arrived for a booked appointment. */
    public Token checkIn(Appointment appointment) {
        if (!appointment.isInPerson()) {
            throw new IllegalStateException("Appointment " + appointment.getNumber()
                    + " is a tele-consultation, no token needed");
        }
        if (!appointment.getStart().toLocalDate().equals(today)) {
            throw new IllegalStateException("Appointment " + appointment.getNumber() + " is on "
                    + appointment.getStart().toLocalDate() + ", not today");
        }
        appointment.markArrived();
        return add(new Token(counter.getBranchCode(), counter.next(), appointment));
    }

    private Token add(Token token) {
        tokens.add(token);
        return token;
    }

    /** Calls the waiting patient with the highest priority, or returns null when nobody is waiting. */
    public Token callNext(Doctor doctor) {
        Token best = null;
        for (Token t : tokens) {
            if (t.getDoctor() != doctor || t.getStatus() != TokenStatus.WAITING) {
                continue;
            }
            if (best == null || priorityOf(t) > priorityOf(best)) {
                best = t;
            }
            if (priorityOf(best) == QueueEligible.MAX_PRIORITY) {
                break;
            }
        }
        if (best != null) {
            best.markServed();
        }
        return best;
    }

    private static int priorityOf(Token token) { return token.getPatient().calculatePriority(); }

    public Token find(int number) {
        for (Token t : tokens) {
            if (t.getNumber() == number) {
                return t;
            }
        }
        throw new IllegalArgumentException("No token with number " + number);
    }

    public int count(TokenStatus status) {
        int count = 0;
        for (Token t : tokens) {
            if (t.getStatus() == status) {
                count++;
            }
        }
        return count;
    }
}
