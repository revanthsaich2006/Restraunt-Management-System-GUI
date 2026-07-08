package ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

import service.AnalyticsService;
import service.AnalyticsService.OrderRecord;

public class AnalyticsPanel extends JPanel {

    private JTextArea displayArea;
    private JButton btnLoad, btnExport;

    public AnalyticsPanel() {
        setLayout(new BorderLayout());

        btnLoad = new JButton("Load Analytics");
        btnExport = new JButton("Export CSV");

        // Set up the listeners to trigger data processing when buttons are clicked
        btnLoad.addActionListener(e -> loadAnalytics());
        btnExport.addActionListener(e -> exportReport());

        JPanel top = new JPanel();
        top.add(btnLoad);
        top.add(btnExport);

        // A simple text area to print out the "receipt-style" summary of data
        displayArea = new JTextArea();
        displayArea.setEditable(false);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);
    }

    /**
     * Pulls data from the service layer, formats it nicely, and updates the UI text area.
     */
    private void loadAnalytics() {
        // Fetch raw order data from the text files
        List<OrderRecord> records = AnalyticsService.loadHistory();
        
        // Group and sum the data for Waiters and specific Menu Items
        Map<String, Double> waiterSales = AnalyticsService.getSalesPerWaiter();
        Map<String, Integer> itemQty = AnalyticsService.getItemQuantities(records);
        String topSeller = AnalyticsService.getTopSeller(itemQty);

        // Assemble the report string in a readable format
        StringBuilder sb = new StringBuilder();

        sb.append("=== SALES PER WAITER ===\n");
        for (String w : waiterSales.keySet()) {
            sb.append(w).append(" : ₩").append(waiterSales.get(w)).append("\n");
        }

        sb.append("\n=== ITEMS SOLD ===\n");
        for (String item : itemQty.keySet()) {
            sb.append(item).append(" : ").append(itemQty.get(item)).append("\n");
        }

        sb.append("\n=== TOP SELLER ===\n");
        sb.append(topSeller);

        // Update the screen with the new report
        displayArea.setText(sb.toString());
    }

    /**
     * Re-calculates the report and saves it as a permanent file on the computer.
     */
    private void exportReport() {
        List<OrderRecord> records = AnalyticsService.loadHistory();
        Map<String, Double> waiterSales = AnalyticsService.getSalesPerWaiter();
        Map<String, Integer> itemQty = AnalyticsService.getItemQuantities(records);
        String topSeller = AnalyticsService.getTopSeller(itemQty);

        // Trigger the file creation and tell the user where it was saved
        String file = AnalyticsService.exportCSV(waiterSales, itemQty, topSeller);
        JOptionPane.showMessageDialog(this, "Report saved: " + file);
    }
}