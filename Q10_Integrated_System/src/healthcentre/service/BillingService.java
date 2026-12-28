package healthcentre.service;

import healthcentre.model.Appointment;
import healthcentre.model.AppointmentStatus;
import healthcentre.model.Bill;
import healthcentre.model.Doctor;
import healthcentre.model.Patient;
import healthcentre.model.Token;
import healthcentre.model.TokenStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class BillingService {
    private final List<FeePolicy> policies;
    private final List<Bill> bills = new ArrayList<>();

    /** The first policy that applies to the patient sets the fee, so the order of the list matters. */
    public BillingService(List<FeePolicy> policies) { this.policies = new ArrayList<>(policies); }

    public Bill createBill(Token token) {
        if (token.getStatus() != TokenStatus.SERVED) {
            throw new IllegalStateException("Token " + token.getLabel() + " has not been served");
        }
        return createBill(token.getLabel(), token.getPatient(), token.getDoctor());
    }

    /** For tele-consultations, which have no token. In-person visits are billed by token. */
    public Bill createBill(Appointment appointment) {
        if (appointment.isInPerson()) {
            throw new IllegalStateException("Appointment " + appointment.getNumber() + " must be billed by token");
        }
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Appointment " + appointment.getNumber() + " is not completed");
        }
        return createBill("TELE-" + appointment.getNumber(), appointment.getPatient(), appointment.getDoctor());
    }

    private Bill createBill(String visit, Patient patient, Doctor doctor) {
        for (Bill b : bills) {
            if (b.getVisit().equals(visit)) {
                throw new IllegalStateException(visit + " is already billed as bill " + b.getNumber());
            }
        }
        FeePolicy policy = policyFor(patient);
        BigDecimal amount = policy.feeFor(doctor.getFee()).setScale(2, RoundingMode.HALF_UP);
        Bill bill = new Bill(bills.size() + 1, visit, patient, policy.getName(), amount);
        bills.add(bill);
        return bill;
    }

    private FeePolicy policyFor(Patient patient) {
        for (FeePolicy policy : policies) {
            if (policy.appliesTo(patient)) {
                return policy;
            }
        }
        throw new IllegalStateException("No fee policy covers " + patient.getName());
    }

    public Bill find(int number) {
        if (number < 1 || number > bills.size()) {
            throw new IllegalArgumentException("No bill with number " + number);
        }
        return bills.get(number - 1);
    }

    public List<Bill> getBills() { return new ArrayList<>(bills); }
}
