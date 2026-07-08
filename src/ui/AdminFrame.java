package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import enums.OrderStatus;
import model.Admin;
import model.MenuItem;
import model.Table;
import service.AnalyticsService;
import service.LowStockMonitor;
import service.StockLogger;
import state.RestaurantState;
import util.ClockThread;

public class AdminFrame extends JFrame {

    private Admin admin;

    // Pulls data from the shared state so the Admin is seeing the same info as the Waiters
    private List<Table> tables = RestaurantState.getInstance().getTables();
    private List<MenuItem> items = RestaurantState.getInstance().getMenuService().getItems();

    private JLabel totalSalesLabel;
    private JPanel tableStatusPanel;
    private List<JButton> tableButtons = new ArrayList<>();

    public AdminFrame(Admin admin) {
        this.admin = admin;

        setTitle("Admin Panel - " + admin.getUsername());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------------- TOP PANEL ----------------
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(18f));
        topPanel.add(title, BorderLayout.CENTER);

        // Live clock thread keeps the time updating in the top corner
        JLabel clock = new JLabel("Clock");
        topPanel.add(clock, BorderLayout.EAST);
        new ClockThread(clock).start();

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        topPanel.add(btnLogout, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);

        // ---------------- TABS ----------------
        // Organizes complex admin duties into simple categories
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Table Status", createTableStatusPanel());
        tabs.addTab("Menu & Stock", createMenuPanel());
        tabs.addTab("Sales Analytics", new AnalyticsPanel());

        add(tabs, BorderLayout.CENTER);

        // Launches the stock watchdog to alert the admin if supplies run low
        new LowStockMonitor(items).start();
    }

    // ================= TABLE STATUS =================

    private JPanel createTableStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        tableStatusPanel = new JPanel(new GridLayout(2, 4, 10, 10));

        tableButtons.clear();
        for (Table t : tables) {
            JButton btn = new JButton("Table " + t.getTableNumber());
            btn.setEnabled(false); // Buttons are just for display here, not interaction
            setTableColor(btn, t.getStatus());
            tableButtons.add(btn);
            tableStatusPanel.add(btn);
        }

        panel.add(tableStatusPanel, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Table Status");
        btnRefresh.addActionListener(e -> refreshTableStatus());
        panel.add(btnRefresh, BorderLayout.SOUTH);

        return panel;
    }

    // Manually updates the visual grid to show current restaurant activity
    private void refreshTableStatus() {
        for (int i = 0; i < tables.size(); i++) {
            Table t = tables.get(i);
            JButton btn = tableButtons.get(i);
            setTableColor(btn, t.getStatus());
        }
    }

    // Visual shorthand: Green = Free, Red = Cooking, Orange = Eating
    private void setTableColor(JButton btn, OrderStatus status) {
        if (status == OrderStatus.EMPTY)
            btn.setBackground(Color.GREEN);
        else if (status == OrderStatus.PREPARING)
            btn.setBackground(Color.RED);
        else if (status == OrderStatus.SERVED)
            btn.setBackground(Color.ORANGE);
    }

    // ================= MENU & STOCK (ADD / DELETE / SAVE) =================

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] cols = { "ID", "Name", "Category", "Price", "Stock", "Image Path" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        // Populate the editable table with our current menu list
        for (MenuItem mi : items) {
            model.addRow(new Object[]{
                    mi.getId(), mi.getName(), mi.getCategory(),
                    mi.getPrice(), mi.getStock(), mi.getImagePath()
            });
        }

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnAdd = new JButton("Add Item");
        JButton btnDelete = new JButton("Delete Item");
        JButton btnSave = new JButton("Save Menu");
        JButton btnRefill = new JButton("Refill Stock");

        // Adds a temporary placeholder row to the UI table
        btnAdd.addActionListener(e -> {
            model.addRow(new Object[]{
                    "M" + (model.getRowCount() + 1), "New Item", "Category", 0.0, 0, "/images/sample.jpg"
            });
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select item to delete");
                return;
            }
            model.removeRow(row);
        });

        // Syncs the UI table back to the MenuService and writes to disk
        btnSave.addActionListener(e -> {
            items.clear();
            for (int i = 0; i < model.getRowCount(); i++) {
                MenuItem item = new MenuItem(
                        model.getValueAt(i, 0).toString(),
                        model.getValueAt(i, 1).toString(),
                        model.getValueAt(i, 2).toString(),
                        Double.parseDouble(model.getValueAt(i, 3).toString()),
                        Integer.parseInt(model.getValueAt(i, 4).toString()),
                        model.getValueAt(i, 5).toString()
                );
                items.add(item);
            }
            RestaurantState.getInstance().getMenuService().saveMenu();
            JOptionPane.showMessageDialog(this, "Menu saved successfully!");
        });

        // Specific logic for restocking: updates the object, the UI, and the logs
        btnRefill.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an item.");
                return;
            }

            String id = model.getValueAt(row, 0).toString();
            MenuItem item = items.stream()
                    .filter(i -> i.getId().equals(id))
                    .findFirst()
                    .orElse(null);

            if (item == null) return;

            String qtyStr = JOptionPane.showInputDialog(this, "Enter refill quantity:");
            if (qtyStr == null || qtyStr.isEmpty()) return;

            int qty = Integer.parseInt(qtyStr);
            item.increaseStock(qty);

            model.setValueAt(item.getStock(), row, 4);
            RestaurantState.getInstance().getMenuService().saveMenu();
            StockLogger.logRefill(item.getName(), qty);
        });

        bottom.add(btnAdd);
        bottom.add(btnDelete);
        bottom.add(btnSave);
        bottom.add(btnRefill);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }
}