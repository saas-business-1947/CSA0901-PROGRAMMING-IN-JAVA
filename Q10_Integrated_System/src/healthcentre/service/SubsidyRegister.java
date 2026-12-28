package healthcentre.service;

import healthcentre.model.Patient;

import java.util.HashMap;
import java.util.Map;

/** Patients holding a valid subsidy card. Kept apart from Patient because the centre grants and withdraws it. */
public class SubsidyRegister {
    private final Map<Patient, String> cards = new HashMap<>();

    public void grant(Patient patient, String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("SUB[0-9]{6}")) {
            throw new IllegalArgumentException("Subsidy card " + cardNumber + " is not SUB followed by 6 digits");
        }
        if (cards.containsValue(cardNumber) && !cardNumber.equals(cards.get(patient))) {
            throw new IllegalStateException("Subsidy card " + cardNumber + " belongs to another patient");
        }
        cards.put(patient, cardNumber);
    }

    public void withdraw(Patient patient) { cards.remove(patient); }

    public boolean isEligible(Patient patient) { return cards.containsKey(patient); }
}
