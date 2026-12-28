package healthcentre.model;

import java.math.BigDecimal;

public class Bill implements Payable {
    private final int number;
    private final String visit;
    private final Patient patient;
    private final String policyName;
    private final BigDecimal amount;
    private BigDecimal paid = BigDecimal.ZERO;

    public Bill(int number, String visit, Patient patient, String policyName, BigDecimal amount) {
        this.number = number;
        this.visit = Validate.text(visit, "Visit reference");
        this.patient = Validate.present(patient, "Patient");
        this.policyName = Validate.text(policyName, "Fee policy");
        this.amount = Validate.notNegative(amount, "Bill amount");
    }

    @Override
    public void pay(BigDecimal sum) {
        if (sum == null || sum.signum() <= 0 || sum.compareTo(getAmountDue()) > 0) {
            throw new IllegalArgumentException("Payment " + sum + " rejected, amount due is " + getAmountDue());
        }
        paid = paid.add(sum);
    }

    @Override public BigDecimal getAmountDue() { return amount.subtract(paid); }

    public int getNumber() { return number; }
    public String getVisit() { return visit; }
    public Patient getPatient() { return patient; }
    public String getPolicyName() { return policyName; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getPaid() { return paid; }

    /** Derived from the amounts, so it can never disagree with them. */
    public PaymentStatus getStatus() {
        if (isSettled()) {
            return PaymentStatus.PAID;
        }
        return paid.signum() == 0 ? PaymentStatus.PENDING : PaymentStatus.PARTIAL;
    }

    @Override
    public String toString() {
        return "Bill " + number + " " + visit + " " + patient.getName() + ": " + amount
                + " (" + policyName + "), due " + getAmountDue() + ", " + getStatus();
    }
}
