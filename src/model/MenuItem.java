package model;

public class MenuItem {
    private String id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private String imagePath; // e.g. "/images/burger.jpg"

    public MenuItem(String id, String name, String category,
                    double price, int stock, String imagePath) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.imagePath = imagePath;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getImagePath() { return imagePath; }

    // Simple helpers to keep inventory counts accurate
    public void decreaseStock(int qty) { this.stock -= qty; }
    public void increaseStock(int qty) { this.stock += qty; }
    public boolean isInStock() { return stock > 0; }

    // Converts the object into a single string line for easy file saving
    public String toCsv() {
        return id + "," + name + "," + category + "," + price + "," + stock + "," + imagePath;
    }

    // Reconstructs a MenuItem from a saved text line; returns null if data is corrupted
    public static MenuItem fromCsv(String line) {
        String[] parts = line.split(",");
        if (parts.length < 6) return null;
        
        String id = parts[0];
        String name = parts[1];
        String category = parts[2];
        double price = Double.parseDouble(parts[3]);
        int stock = Integer.parseInt(parts[4]);
        String imagePath = parts[5];
        
        return new MenuItem(id, name, category, price, stock, imagePath);
    }
}