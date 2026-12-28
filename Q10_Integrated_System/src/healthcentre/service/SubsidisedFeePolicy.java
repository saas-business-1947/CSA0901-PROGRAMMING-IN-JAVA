package healthcentre.service;

import healthcentre.model.Patient;

import java.math.BigDecimal;

public class SubsidisedFeePolicy implements FeePolicy {
    public static final String NAME = "subsidised 50%";
    private static final BigDecimal SHARE = new BigDecimal("0.50");

    private final SubsidyRegister register;

    public SubsidisedFeePolicy(SubsidyRegister register) { this.register = register; }

    @Override public String getName() { return NAME; }
    @Override public boolean appliesTo(Patient patient) { return register.isEligible(patient); }
    @Override public BigDecimal feeFor(BigDecimal consultationFee) { return consultationFee.multiply(SHARE); }
}
