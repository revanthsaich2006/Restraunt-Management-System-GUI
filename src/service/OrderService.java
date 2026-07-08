package service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;

import model.Order;
import util.PathsUtil;

public class OrderService {

    // Appends a new active order to the bottom of the pending file
    public static void savePendingOrder(Order order) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PathsUtil.ORDERS_PENDING_FILE, true))) {
            pw.println(order.toCsv());
        } catch (Exception e) {
            System.err.println("Error saving pending order: " + e.getMessage());
        }
    }

    // Records a completed order into our permanent history log
    public static void saveToHistory(Order order) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PathsUtil.ORDERS_HISTORY_FILE, true))) {
            pw.println(order.toCsv());
        } catch (Exception e) {
            System.err.println("Error saving history order: " + e.getMessage());
        }
    }

    /**
     * Deletes an order from the pending list by rewriting the file 
     * without the line matching the given orderId.
     */
    public static void removeFromPending(String orderId) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(PathsUtil.ORDERS_PENDING_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Keep everything that DOESN'T start with our ID
                if (!line.startsWith(orderId + ",")) {
                    sb.append(line).append("\n");
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading pending orders: " + e.getMessage());
        }
        
        // Save the filtered list back to the file
        try (PrintWriter pw = new PrintWriter(new FileWriter(PathsUtil.ORDERS_PENDING_FILE))) {
            pw.print(sb.toString());
        } catch (Exception e) {
            System.err.println("Error rewriting pending orders: " + e.getMessage());
        }
    }
}