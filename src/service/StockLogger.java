package service;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

import util.PathsUtil;

public class StockLogger {

    /**
     * Records whenever a staff member restocks an item.
     * This creates a timestamped audit trail so management can track inventory flow.
     */
    public static void logRefill(String itemName, int qty) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PathsUtil.STOCK_LOG_FILE, true))) {
            // Log the exact date, time, and amount added to the storage file
            pw.println(LocalDateTime.now().toString()
                    + " - Refilled " + qty + " units of " + itemName);
        } catch (Exception e) {
            // Silently log errors to console to avoid crashing the main UI flow
            System.err.println("Error logging stock refill: " + e.getMessage());
        }
    }
}