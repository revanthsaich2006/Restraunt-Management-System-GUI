package service;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class AnalyticsService {

    private static final String HISTORY_FILE = "data/orders_history.txt";

    /**
     * Reads the master history file and converts every line into a list of OrderRecords.
     * Includes plenty of console feedback to help us debug if the file format changes.
     */
    public static List<OrderRecord> loadHistory() {
        List<OrderRecord> list = new ArrayList<>();

        try {
            File f = new File(HISTORY_FILE);

            // Log file details so we know exactly what the program is looking at
            System.out.println("====================================================");
            System.out.println("READING ORDER HISTORY FILE");
            System.out.println("Path: " + f.getAbsolutePath());

            if (!f.exists()) {
                System.out.println("❌ HISTORY FILE NOT FOUND");
                return list;
            }

            List<String> lines = Files.readAllLines(f.toPath());

            for (String line : lines) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",", 6);

                // Ensure the line has enough data points before trying to parse it
                if (parts.length < 6) {
                    System.out.println("❌ INVALID LINE — skipping");
                    continue;
                }

                String orderId = parts[0];
                String waiter = parts[2];
                String datetime = parts[3];
                String itemsString = parts[4];
                double total = Double.parseDouble(parts[5]);

                list.add(new OrderRecord(orderId, waiter, itemsString, total, datetime));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Calculates how much money each waiter has brought in
    public static Map<String, Double> getSalesByWaiter(List<OrderRecord> list) {
        Map<String, Double> map = new HashMap<>();

        for (OrderRecord record : list) {
            // Add the current order total to the waiter's existing tally
            map.put(record.waiter,
                    map.getOrDefault(record.waiter, 0.0) + record.total);
        }

        return map;
    }

    public static Map<String, Double> getSalesPerWaiter() {
        return getSalesByWaiter(loadHistory());
    }

    // Filters history to sum up only the orders made on today's date
    public static double getTotalSalesToday() {
        List<OrderRecord> list = loadHistory();
        String today = java.time.LocalDate.now().toString(); 

        double sum = 0;
        for (OrderRecord record : list) {
            if (record.datetime.startsWith(today)) {
                sum += record.total;
            }
        }
        return sum;
    }

    /**
     * Digs into the semicolon-separated item list (e.g., "Burger:2;Fries:1")
     * to count exactly how many of each item were sold in total.
     */
    public static Map<String, Integer> getItemQuantities(List<OrderRecord> list) {
        Map<String, Integer> map = new HashMap<>();

        for (OrderRecord record : list) {
            String[] tokens = record.items.split(";");

            for (String t : tokens) {
                if (t.trim().isEmpty()) continue;

                String[] pair = t.split(":");
                String itemName = pair[0].trim();
                int qty = Integer.parseInt(pair[1].trim());

                map.put(itemName, map.getOrDefault(itemName, 0) + qty);
            }
        }
        return map;
    }

    // Finds the item with the highest quantity sold
    public static String getTopSeller(Map<String, Integer> itemCounts) {
        String top = null;
        int max = 0;

        for (String item : itemCounts.keySet()) {
            int q = itemCounts.get(item);
            if (q > max) {
                max = q;
                top = item;
            }
        }

        return (top == null) ? "No sales" : top + " (" + max + " sold)";
    }

    /**
     * Generates a timestamped CSV file so management can open the data in Excel.
     */
    public static String exportCSV(
            Map<String, Double> waiterSales,
            Map<String, Integer> itemQty,
            String topSeller) {

        try {
            Files.createDirectories(Paths.get("data/analytics"));
            String filename = "data/analytics/analytics_" + System.currentTimeMillis() + ".csv";

            PrintWriter out = new PrintWriter(new FileWriter(filename));

            out.println("=== SALES PER WAITER ===");
            for (String w : waiterSales.keySet()) {
                out.println(w + "," + waiterSales.get(w));
            }

            out.println("\n=== ITEMS SOLD ===");
            for (String item : itemQty.keySet()) {
                out.println(item + "," + itemQty.get(item));
            }

            out.println("\nTop Seller," + topSeller);

            out.close();
            return filename;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * A simple data holder representing one line of our history file.
     */
    public static class OrderRecord {
        String orderId;
        String waiter;
        String items;
        double total;
        String datetime;

        public OrderRecord(String id, String waiter, String items, double total, String datetime) {
            this.orderId = id;
            this.waiter = waiter;
            this.items = items;
            this.total = total;
            this.datetime = datetime;
        }
    }
}