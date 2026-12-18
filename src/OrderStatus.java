/**
 * The lifecycle statuses of an order and the transitions allowed between them.
 */
public enum OrderStatus {
    PENDING("Waiting for payment"),
    PAID("Paid, waiting to be shipped"),
    SHIPPED("On the way to the customer"),
    DELIVERED("Delivered to the customer"),
    CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    /**
     * Returns the human-readable description of this status.
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns true only when an order in this status may move to {@code next}.
     */
    public boolean canMoveTo(OrderStatus next) {
        if (next == null) {
            return false;
        }
        switch (this) {
            case PENDING:
                return next == PAID || next == CANCELLED;
            case PAID:
                return next == SHIPPED || next == CANCELLED;
            case SHIPPED:
                return next == DELIVERED;
            case DELIVERED:
            case CANCELLED:
            default:
                return false;
        }
    }
}
