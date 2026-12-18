/**
 * Common parent of every product sold by ShopEase.
 *
 * <p>Each concrete product type supplies its own pricing rule by overriding
 * {@link #calculateItemTotal(int)} and {@link #getPricingNote()}.</p>
 */
public abstract class Product {
    private final String id;
    private final String name;
    private final double basePrice;

    public Product(String id, String name, double basePrice) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (!(basePrice > 0)) {
            throw new IllegalArgumentException("Base price must be greater than 0.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.basePrice = basePrice;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    /**
     * Returns the total price for buying {@code quantity} units of this product.
     */
    public abstract double calculateItemTotal(int quantity);

    /**
     * Returns a short description of this product's pricing rule.
     */
    public abstract String getPricingNote();

    /**
     * Shared quantity guard for every product's pricing rule.
     */
    protected final void validateQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }

    /**
     * Rounds a money amount to two decimal places.
     */
    protected static double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
