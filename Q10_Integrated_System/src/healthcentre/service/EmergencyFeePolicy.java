package healthcentre.service;

import healthcentre.model.EmergencyPatient;
import healthcentre.model.Patient;

import java.math.BigDecimal;

public class EmergencyFeePolicy implements FeePolicy {
    private static final BigDecimal SURCHARGE = new BigDecimal("200.00");

    @Override public String getName() { return "emergency +200"; }
    @Override public boolean appliesTo(Patient patient) { return patient instanceof EmergencyPatient; }
    @Override public BigDecimal feeFor(BigDecimal consultationFee) { return consultationFee.add(SURCHARGE); }
}
