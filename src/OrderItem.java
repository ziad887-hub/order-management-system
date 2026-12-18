/**
 * One line in an order: a product and the number of units requested.
 */
public class OrderItem {
    private final Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns this line's total by asking its product to price the quantity.
     */
    public double getTotal() {
        return product.calculateItemTotal(quantity);
    }

    /**
     * Adds units to this line without exceeding the maximum quantity of 50.
     */
    public void increaseQuantity(int extra) {
        if (extra < 1) {
            throw new IllegalArgumentException("Extra quantity must be at least 1.");
        }
        if (extra > 50 - quantity) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }
        quantity += extra;
    }
}
