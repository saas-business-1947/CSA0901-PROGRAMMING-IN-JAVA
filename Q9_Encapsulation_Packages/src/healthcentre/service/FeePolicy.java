package healthcentre.service;

import healthcentre.model.Patient;

import java.math.BigDecimal;

public interface FeePolicy {
    String getName();

    boolean appliesTo(Patient patient);

    BigDecimal feeFor(BigDecimal consultationFee);
}
