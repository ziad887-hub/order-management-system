import java.util.ArrayList;
import java.util.List;

/**
 * Holds the product catalog and every order created during the program run.
 */
public class Store {
    private final List<Product> catalog;
    private final List<Order> orders;
    private int nextOrderNumber;

    public Store() {
        catalog = new ArrayList<>();
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350.00));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120.00, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480.00, 30.00));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45.00, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900.00));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260.00, 20.00));

        orders = new ArrayList<>();
        nextOrderNumber = 1001;
    }

    /**
     * Returns a read-only list of the catalog products in display order.
     */
    public List<Product> getCatalog() {
        return List.copyOf(catalog);
    }

    /**
     * Finds a catalog product by ID, ignoring case and surrounding spaces.
     */
    public Product findProduct(String productId) {
        String key = productId == null ? "" : productId.trim();
        for (Product product : catalog) {
            if (product.getId().equalsIgnoreCase(key)) {
                return product;
            }
        }
        throw new IllegalArgumentException("Product not found: "
                + (productId == null ? "null" : key));
    }

    /**
     * Creates and stores a new PENDING order with the next sequential ID.
     */
    public Order createOrder(String customerName) {
        String orderId = "ORD-" + nextOrderNumber;
        Order order = new Order(orderId, customerName);
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    /**
     * Finds an order by ID, ignoring case and surrounding spaces.
     */
    public Order findOrder(String orderId) {
        String key = orderId == null ? "" : orderId.trim();
        for (Order order : orders) {
            if (order.getOrderId().equalsIgnoreCase(key)) {
                return order;
            }
        }
        throw new IllegalArgumentException("Order not found: "
                + (orderId == null ? "null" : key));
    }

    /**
     * Returns a read-only list of all orders in creation order.
     */
    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }
}
