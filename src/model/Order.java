package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {

    // Standard business rates for extra fees
    private static final double SERVICE_CHARGE_RATE = 0.05; // 5%
    private static final double TAX_RATE = 0.03;            // 3%

    private String orderId;
    private Table table;
    private Waiter waiter;
    private LocalDateTime orderTime;
    private List<OrderItem> items;

    public Order(String orderId, Table table, Waiter waiter) {
        this.orderId = orderId;
        this.table = table;
        this.waiter = waiter;
        this.orderTime = LocalDateTime.now(); // Automatically timestamps the order creation
        this.items = new ArrayList<>();
    }

    public void addItem(MenuItem item, int qty) {
        // If the item is already in the list, just bump up the quantity
        for (OrderItem oi : items) {
            if (oi.getItem().getId().equals(item.getId())) {
                oi.increaseQuantity(qty);
                return;
            }
        }
        // Otherwise, add it as a brand new line item
        items.add(new OrderItem(item, qty));
    }

    public List<OrderItem> getItems() { return items; }
    public String getOrderId() { return orderId; }
    public Table getTable() { return table; }
    public Waiter getWaiter() { return waiter; }
    public LocalDateTime getOrderTime() { return orderTime; }

    // ---------------- CALCULATIONS ----------------

    // Sums up the price of all items before fees
    public double getSubtotal() {
        double subtotal = 0;
        for (OrderItem oi : items) {
            subtotal += oi.getSubtotal();
        }
        return subtotal;
    }

    public double getServiceCharge() {
        return getSubtotal() * SERVICE_CHARGE_RATE;
    }

    public double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    public double getGrandTotal() {
        return getSubtotal() + getServiceCharge() + getTax();
    }

    // Formats the order details into a single string for storage
    public String toCsv() {
        StringBuilder itemsStr = new StringBuilder();
        for (OrderItem oi : items) {
            itemsStr.append(oi.getItem().getName())
                    .append(":")
                    .append(oi.getQuantity())
                    .append(";");
        }

        return orderId + ","
                + table.getTableNumber() + ","
                + waiter.getUsername() + ","
                + orderTime + ","
                + itemsStr + ","
                + getGrandTotal();
    }
}