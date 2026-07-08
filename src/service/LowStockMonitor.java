package service;

import java.util.List;
import javax.swing.JOptionPane;
import model.MenuItem;

/**
 * A background thread that constantly keeps an eye on the pantry.
 * It alerts the staff if any items are running dangerously low.
 */
public class LowStockMonitor extends Thread {

    private List<MenuItem> menu;

    public LowStockMonitor(List<MenuItem> menu) {
        this.menu = menu;
    }

    @Override
    public void run() {
        while (true) {
            try {
                for (MenuItem item : menu) {
                    // Check if we have 3 or fewer items remaining
                    if (item.getStock() <= 3) {
                        // Pop up a warning on the screen for the staff
                        JOptionPane.showMessageDialog(null,
                                " LOW STOCK: " + item.getName() + " (" + item.getStock() + " left)",
                                "Low Stock Warning", JOptionPane.WARNING_MESSAGE);
                    }
                }
                // Pause for 15 seconds before checking again to avoid freezing the system or spamming alerts
                Thread.sleep(15000);
            } catch (Exception e) {
                // If the thread is interrupted, shut down the monitor gracefully
                break;
            }
        }
    }
}