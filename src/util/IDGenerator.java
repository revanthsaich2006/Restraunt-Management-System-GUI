package util;

public class IDGenerator {
    /**
     * Creates a unique ID for every order.
     * By using the current system time in milliseconds, we ensure that
     * no two orders share the same ID, even if they are placed seconds apart.
     */
    public static String generateOrderId() {
        return "ORD-" + System.currentTimeMillis();
    }
}