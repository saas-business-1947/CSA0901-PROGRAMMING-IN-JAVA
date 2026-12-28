package healthcentre.model;

import java.math.BigDecimal;

public interface Payable {
    BigDecimal getAmountDue();

    void pay(BigDecimal amount);

    default boolean isSettled() {
        return getAmountDue().signum() == 0;
    }
}
