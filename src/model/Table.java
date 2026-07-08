package model;

import enums.OrderStatus;

public class Table {
    private int tableNumber;
    private OrderStatus status; // Tracks if the table is empty, occupied, or waiting for food
    private Order currentOrder; // Stores the active tab for the people sitting here

    public Table(int tableNumber) {
        this.tableNumber = tableNumber;
        // All tables start as available/empty by default
        this.status = OrderStatus.EMPTY;
        this.currentOrder = null;
    }

    public int getTableNumber() { return tableNumber; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Order getCurrentOrder() { return currentOrder; }
    
    // Links a new order to this table when guests arrive
    public void setCurrentOrder(Order currentOrder) { this.currentOrder = currentOrder; }
}