package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.*;

import enums.OrderStatus;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.Table;
import model.Waiter;
import service.MenuService;
import service.OrderService;
import util.BillGenerator;
import util.IDGenerator;

public class WaiterOrderPanel extends JPanel {

    private Waiter waiter;
    private Table table;
    private MenuService menuService;

    private JTextArea orderSummary;
    private JLabel totalLabel;
    private JLabel orderStatusLabel;

    private Runnable backCallback;

    public WaiterOrderPanel(Waiter waiter, Table table,
                            MenuService menuService, Runnable backCallback) {

        this.waiter = waiter;
        this.table = table;
        this.menuService = menuService;
        this.backCallback = backCallback;

        setLayout(new BorderLayout());

        // ---------------- BACK BUTTON ----------------
        JButton btnBack = new JButton("← Back to Tables");
        btnBack.addActionListener(e -> backCallback.run());
        add(btnBack, BorderLayout.NORTH);

        // ---------------- MENU PANEL ----------------
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(menuPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        buildMenu(menuPanel);

        // ---------------- RIGHT PANEL ----------------
        JPanel rightPanel = new JPanel(new BorderLayout());

        // Order Status Label (TOP RIGHT)
        orderStatusLabel = new JLabel("Order Status: EMPTY");
        orderStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        orderStatusLabel.setForeground(Color.GRAY);
        orderStatusLabel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        rightPanel.add(orderStatusLabel, BorderLayout.NORTH);

        // Order Summary (CENTER RIGHT)
        orderSummary = new JTextArea(18, 22);
        orderSummary.setEditable(false);
        rightPanel.add(new JScrollPane(orderSummary), BorderLayout.CENTER);

        // Bottom Panel (Total + Buttons)
        JPanel bottomPanel = new JPanel(new BorderLayout());

        totalLabel = new JLabel("Total: ₩0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        bottomPanel.add(totalLabel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 6));
        JButton btnOrder = new JButton("ORDER");
        JButton btnServed = new JButton("SERVED");
        JButton btnBill = new JButton("GENERATE BILL");

        btnOrder.addActionListener(e -> markPreparing());
        btnServed.addActionListener(e -> markServed());
        btnBill.addActionListener(e -> generateBill());

        btnPanel.add(btnOrder);
        btnPanel.add(btnServed);
        btnPanel.add(btnBill);

        bottomPanel.add(btnPanel, BorderLayout.SOUTH);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.EAST);

        refreshSummary();
    }

    // ---------------- ENSURE ORDER ----------------
    private void ensureOrderExists() {
        if (table.getCurrentOrder() == null) {
            table.setCurrentOrder(
                new Order(IDGenerator.generateOrderId(), table, waiter)
            );
        }
    }

    // ---------------- BUILD MENU ----------------
    private void buildMenu(JPanel menuPanel) {

        Map<String, List<MenuItem>> categories = new LinkedHashMap<>();

        for (MenuItem item : menuService.getItems()) {
            categories
                .computeIfAbsent(item.getCategory(), k -> new ArrayList<>())
                .add(item);
        }

        for (String category : categories.keySet()) {

            JLabel catLabel = new JLabel(category.toUpperCase());
            catLabel.setFont(new Font("Arial", Font.BOLD, 18));
            catLabel.setBorder(BorderFactory.createEmptyBorder(16, 10, 6, 0));
            menuPanel.add(catLabel);

            for (MenuItem item : categories.get(category)) {
                menuPanel.add(createMenuCard(item));
            }
        }
    }

    // ---------------- MENU CARD ----------------
    private JPanel createMenuCard(MenuItem item) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JLabel imgLabel = new JLabel();
        imgLabel.setPreferredSize(new Dimension(140, 140));

        try {
            URL url = getClass().getResource(item.getImagePath());
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image scaled = icon.getImage()
                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                imgLabel.setIcon(new ImageIcon(scaled));
            } else {
                imgLabel.setText("No Image");
            }
        } catch (Exception e) {
            imgLabel.setText("No Image");
        }

        card.add(imgLabel, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(item.getName() + "  ₩" + item.getPrice());
        name.setFont(new Font("Arial", Font.BOLD, 15));

        JLabel stock = new JLabel("Stock: " + item.getStock());

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> {
            if (!item.isInStock()) {
                JOptionPane.showMessageDialog(this,
                        "Out of stock!",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            ensureOrderExists();
            item.decreaseStock(1);
            table.getCurrentOrder().addItem(item, 1);
            stock.setText("Stock: " + item.getStock());
            menuService.saveMenu();
            refreshSummary();
        });

        info.add(name);
        info.add(stock);
        info.add(Box.createVerticalStrut(5));
        info.add(addBtn);

        card.add(info, BorderLayout.CENTER);
        return card;
    }

    // ---------------- SUMMARY ----------------
    private void refreshSummary() {

        if (table.getCurrentOrder() == null) {
            orderSummary.setText("");
            totalLabel.setText("Total: ₩0");
            orderStatusLabel.setText("Order Status: EMPTY");
            orderStatusLabel.setForeground(Color.GRAY);
            return;
        }

        Order order = table.getCurrentOrder();
        StringBuilder sb = new StringBuilder();

        for (OrderItem oi : order.getItems()) {
            sb.append(oi.getItem().getName())
              .append(" x ")
              .append(oi.getQuantity())
              .append(" = ₩")
              .append(oi.getSubtotal())
              .append("\n");
        }

        sb.append("\nSubtotal: ₩").append(order.getSubtotal()).append("\n");
        sb.append("Service Charge (5%): ₩").append(order.getServiceCharge()).append("\n");
        sb.append("Tax (3%): ₩").append(order.getTax()).append("\n");
        sb.append("--------------------------\n");
        sb.append("Grand Total: ₩").append(order.getGrandTotal());

        orderSummary.setText(sb.toString());
        totalLabel.setText("Total: ₩" + order.getGrandTotal());
    }

    // ---------------- ACTIONS ----------------
    private void markPreparing() {
        ensureOrderExists();
        table.setStatus(OrderStatus.PREPARING);
        OrderService.savePendingOrder(table.getCurrentOrder());

        orderStatusLabel.setText("Order Status: ORDERED / PREPARING");
        orderStatusLabel.setForeground(new Color(255, 140, 0)); // orange

        refreshSummary();
    }

    private void markServed() {
        if (table.getCurrentOrder() == null) return;

        table.setStatus(OrderStatus.SERVED);
        orderStatusLabel.setText("Order Status: SERVED");
        orderStatusLabel.setForeground(new Color(0, 128, 0)); // green

        refreshSummary();
    }

    private void generateBill() {

        if (table.getCurrentOrder() == null) {
            JOptionPane.showMessageDialog(this,
                    "No order available to generate bill.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Save order
        OrderService.removeFromPending(table.getCurrentOrder().getOrderId());
        OrderService.saveToHistory(table.getCurrentOrder());

        // Generate PDF
        String fileName = BillGenerator.generateBillPDF(table.getCurrentOrder());
        String fullPath = new java.io.File(fileName).getAbsolutePath();

        // Success popup
        JOptionPane.showMessageDialog(this,
                "Bill Generated Successfully!\n\nSaved at:\n" + fullPath,
                "Bill Generated",
                JOptionPane.INFORMATION_MESSAGE);

        // Reset table
        table.setStatus(OrderStatus.EMPTY);
        table.setCurrentOrder(null);

        orderStatusLabel.setText("Order Status: EMPTY");
        orderStatusLabel.setForeground(Color.GRAY);

        backCallback.run();
    }
}
