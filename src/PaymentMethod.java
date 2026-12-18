/**
 * Behaviour shared by every simulated payment method.
 */
public interface PaymentMethod {
    /**
     * Returns a short display name for this payment method.
     */
    String getName();

    /**
     * Returns the fee charged for paying an order with the given total.
     */
    double calculateFee(double orderTotal);

    /**
     * Tries to take the given amount.
     *
     * @return true if the simulated payment is accepted, false if it is declined
     */
    boolean pay(double amount);
}
