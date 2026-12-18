import java.util.ArrayList;
import java.util.List;

/**
 * An order with its items, payment information and lifecycle status.
 */
public class Order {
    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private String paymentMethodName;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.orderId = orderId;
        this.customerName = customerName.trim();
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.paymentMethodName = "";
        this.paymentFee = 0.0;
        this.amountPaid = 0.0;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    /**
     * Returns a read-only copy of this order's lines.
     */
    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    /**
     * Adds a product line, or increases the quantity of an existing line.
     */
    public OrderItem addItem(Product product, int quantity) {
        ensurePendingForItemChange();
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }

        for (OrderItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(product.getId())) {
                if (quantity > 50 - item.getQuantity()) {
                    throw new IllegalArgumentException("Quantity must be between 1 and 50.");
                }
                item.increaseQuantity(quantity);
                return item;
            }
        }

        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        return newItem;
    }

    /**
     * Removes the line with the given product ID, ignoring case and spaces.
     */
    public void removeItem(String productId) {
        ensurePendingForItemChange();
        String key = productId == null ? "" : productId.trim();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equalsIgnoreCase(key)) {
                items.remove(i);
                return;
            }
        }
        String display = productId == null ? "null" : key;
        throw new IllegalArgumentException(
                "Product " + display + " is not in order " + orderId + ".");
    }

    /**
     * Returns the sum of all line totals, or 0.00 for an empty order.
     */
    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getTotal();
        }
        return roundMoney(total);
    }

    /**
     * Attempts to pay for this order using the given payment method.
     */
    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }
        ensureCanMoveTo(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }

        double total = calculateTotal();
        double fee = roundMoney(method.calculateFee(total));
        double amount = roundMoney(total + fee);
        if (!method.pay(amount)) {
            return false;
        }

        this.paymentMethodName = method.getName();
        this.paymentFee = fee;
        this.amountPaid = amount;
        this.status = OrderStatus.PAID;
        return true;
    }

    /**
     * Moves the order from PAID to SHIPPED.
     */
    public void ship() {
        moveTo(OrderStatus.SHIPPED);
    }

    /**
     * Moves the order from SHIPPED to DELIVERED.
     */
    public void deliver() {
        moveTo(OrderStatus.DELIVERED);
    }

    /**
     * Cancels a PENDING or PAID order and returns the refund amount.
     */
    public double cancel() {
        ensureCanMoveTo(OrderStatus.CANCELLED);
        double refund = status == OrderStatus.PAID ? calculateTotal() : 0.0;
        status = OrderStatus.CANCELLED;
        return refund;
    }

    private void ensurePendingForItemChange() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Items can only be changed while the order is PENDING. Current status: " + status);
        }
    }

    private void ensureCanMoveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(
                    "Cannot move order " + orderId + " from " + status + " to " + next + ".");
        }
    }

    private void moveTo(OrderStatus next) {
        ensureCanMoveTo(next);
        this.status = next;
    }

    private static double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
