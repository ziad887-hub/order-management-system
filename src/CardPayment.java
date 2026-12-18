/**
 * Simulated card payment with a spending limit.
 */
public class CardPayment implements PaymentMethod {
    private final String cardHolderName;
    private final String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Card holder name cannot be empty.");
        }
        if (cardNumber == null || !cardNumber.matches("[0-9]{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (!(availableLimit > 0)) {
            throw new IllegalArgumentException("Available limit must be greater than 0.");
        }
        this.cardHolderName = cardHolderName.trim();
        this.cardNumber = cardNumber;
        this.availableLimit = availableLimit;
    }

    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(12);
    }

    @Override
    public double calculateFee(double orderTotal) {
        return Math.round(orderTotal * 0.02 * 100.0) / 100.0;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit = Math.round((availableLimit - amount) * 100.0) / 100.0;
            return true;
        }
        return false;
    }
}
