import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console user interface for the ShopEase Order Manager.
 *
 * <p>This class only handles input and output. Pricing, fees and status rules
 * live in the model classes.</p>
 */
public class Main {

    public static void main(String[] args) {
        Store store = new Store();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String input = prompt(scanner, "Choose an option: ");
            if (input == null) {
                break;
            }

            try {
                int choice = parseInt(input);
                if (choice < 0 || choice > 10) {
                    throw new IllegalArgumentException(
                            "Invalid option. Please choose a number from the menu.");
                }

                switch (choice) {
                    case 0:
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    case 1:
                        viewProducts(store);
                        break;
                    case 2:
                        createOrder(store, scanner);
                        break;
                    case 3:
                        addProductToOrder(store, scanner);
                        break;
                    case 4:
                        removeProductFromOrder(store, scanner);
                        break;
                    case 5:
                        viewOrderDetails(store, scanner);
                        break;
                    case 6:
                        payForOrder(store, scanner);
                        break;
                    case 7:
                        shipOrder(store, scanner);
                        break;
                    case 8:
                        deliverOrder(store, scanner);
                        break;
                    case 9:
                        cancelOrder(store, scanner);
                        break;
                    case 10:
                        viewAllOrders(store);
                        break;
                    default:
                        break;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    private static void viewProducts(Store store) {
        System.out.println();
        System.out.println("--- Product Catalog ---");
        System.out.println(String.format(Locale.US, "%-4s %-18s %8s   %s",
                "ID", "Name", "Price", "Pricing"));
        for (Product product : store.getCatalog()) {
            System.out.println(String.format(Locale.US, "%-4s %-18s %8.2f   %s",
                    product.getId(),
                    product.getName(),
                    product.getBasePrice(),
                    product.getPricingNote()));
        }
    }

    private static void createOrder(Store store, Scanner scanner) {
        String name = prompt(scanner, "Customer name: ");
        if (name == null) {
            return;
        }
        Order order = store.createOrder(name);
        System.out.println("Order " + order.getOrderId() + " created for "
                + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProductToOrder(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);

        String productInput = prompt(scanner, "Product ID: ");
        if (productInput == null) {
            return;
        }
        Product product = store.findProduct(productInput);

        String quantityInput = prompt(scanner, "Quantity: ");
        if (quantityInput == null) {
            return;
        }
        int quantity = parseInt(quantityInput);

        OrderItem item = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + item.getProduct().getName()
                + " to " + order.getOrderId() + ". Now: quantity " + item.getQuantity()
                + ", line total " + formatAmount(item.getTotal()));
    }

    private static void removeProductFromOrder(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);

        String productInput = prompt(scanner, "Product ID: ");
        if (productInput == null) {
            return;
        }

        order.removeItem(productInput);
        String productLabel = productInput.trim().toUpperCase(Locale.ROOT);
        System.out.println("Removed " + productLabel + " from " + order.getOrderId()
                + ". New total: " + formatAmount(order.calculateTotal()));
    }

    private static void viewOrderDetails(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);

        System.out.println("----------------------------------------------");
        System.out.println("Order: " + order.getOrderId()
                + "        Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus()
                + " (" + order.getStatus().getLabel() + ")");
        System.out.println("----------------------------------------------");

        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.println(String.format(Locale.US, "%-3s %-18s %-5s %10s",
                    "#", "Product", "Qty", "Line Total"));
            int lineNumber = 1;
            for (OrderItem item : items) {
                System.out.println(String.format(Locale.US, "%-3d %-18s %-5d %10.2f",
                        lineNumber++,
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotal()));
            }
        }

        System.out.println("----------------------------------------------");
        System.out.println("Order Total: " + formatAmount(order.calculateTotal()));
        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + formatAmount(order.getPaymentFee())
                    + " | Amount charged: " + formatAmount(order.getAmountPaid()));
        }
    }

    private static void payForOrder(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);

        System.out.println("Order total: " + formatAmount(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery  2. Card  3. Wallet");
        String methodInput = prompt(scanner, "Choose method: ");
        if (methodInput == null) {
            return;
        }
        int methodChoice = parseInt(methodInput);

        PaymentMethod method;
        switch (methodChoice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2: {
                String holder = prompt(scanner, "Card holder name: ");
                if (holder == null) {
                    return;
                }
                String cardNumber = prompt(scanner, "Card number: ");
                if (cardNumber == null) {
                    return;
                }
                String limitInput = prompt(scanner, "Available limit: ");
                if (limitInput == null) {
                    return;
                }
                double limit = parseDouble(limitInput);
                method = new CardPayment(holder, cardNumber.trim(), limit);
                break;
            }
            case 3: {
                String phoneNumber = prompt(scanner, "Phone number: ");
                if (phoneNumber == null) {
                    return;
                }
                String balanceInput = prompt(scanner, "Balance: ");
                if (balanceInput == null) {
                    return;
                }
                double balance = parseDouble(balanceInput);
                method = new WalletPayment(phoneNumber.trim(), balance);
                break;
            }
            default:
                throw new IllegalArgumentException(
                        "Invalid payment method choice. Please choose 1, 2, or 3.");
        }

        boolean paid = order.pay(method);
        if (paid) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " + formatAmount(order.calculateTotal())
                    + " | Fee: " + formatAmount(order.getPaymentFee())
                    + " | Amount charged: " + formatAmount(order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now "
                    + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName()
                    + ". Order " + order.getOrderId() + " is still "
                    + order.getStatus() + ".");
        }
    }

    private static void shipOrder(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now "
                + order.getStatus() + ".");
    }

    private static void deliverOrder(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now "
                + order.getStatus() + ".");
    }

    private static void cancelOrder(Store store, Scanner scanner) {
        String orderInput = prompt(scanner, "Order ID: ");
        if (orderInput == null) {
            return;
        }
        Order order = store.findOrder(orderInput);
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now "
                + order.getStatus() + ".");
        if (refund > 0) {
            System.out.println("Refund: " + formatAmount(refund)
                    + " (the payment fee of " + formatAmount(order.getPaymentFee())
                    + " is not refunded)");
        } else {
            System.out.println("No refund is needed.");
        }
    }

    private static void viewAllOrders(Store store) {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }

        System.out.println("--- All Orders ---");
        System.out.println(String.format(Locale.US, "%-10s %-16s %-7s %-10s %s",
                "Order ID", "Customer", "Lines", "Total", "Status"));
        for (Order order : orders) {
            System.out.println(String.format(Locale.US, "%-10s %-16s %-7d %-10.2f %s",
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getItems().size(),
                    order.calculateTotal(),
                    order.getStatus()));
        }
    }

    private static String prompt(Scanner scanner, String text) {
        System.out.print(text);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static double parseDouble(String value) {
        try {
            double parsed = Double.parseDouble(value.trim());
            if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static String formatAmount(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}
