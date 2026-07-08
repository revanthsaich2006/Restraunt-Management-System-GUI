package model;

public class OrderItem {

    private MenuItem item;
    private int quantity;

    public OrderItem(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    // Adds more of the same item to an existing line in the order
    public void increaseQuantity(int qty) {
        this.quantity += qty;
    }

    // Calculates the total cost for this specific item type
    public double getSubtotal() {
        return item.getPrice() * quantity;
    }
}