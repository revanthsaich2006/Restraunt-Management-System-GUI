package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.*;

import model.Table;
import model.Waiter;
import service.MenuService;
import state.RestaurantState;
import util.ClockThread;

public class WaiterFrame extends JFrame {

    private Waiter waiter;

    // Get shared tables from global state
    private List<Table> tables = RestaurantState.getInstance().getTables();
    private MenuService menuService = RestaurantState.getInstance().getMenuService();

    private Map<Integer, JButton> tableButtons = new HashMap<>();

    private JPanel cardPanel;
    private CardLayout cardLayout;

    private WaiterTablePanel tablePanel;

    public WaiterFrame(Waiter waiter) {
        this.waiter = waiter;

        setTitle("Waiter Panel - " + waiter.getUsername());
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Waiter Dashboard", SwingConstants.CENTER);
        topPanel.add(lblTitle, BorderLayout.CENTER);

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

        // CARD LAYOUT
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // CREATE TABLE BUTTONS
        for (Table t : tables) {
            JButton btn = new JButton("Table " + t.getTableNumber());
            btn.setFocusPainted(false);
            tableButtons.put(t.getTableNumber(), btn);
        }

        // TABLE PANEL
        tablePanel = new WaiterTablePanel(tables, tableButtons);
        cardPanel.add(tablePanel, "TABLES");

        // CLICK ACTIONS FOR TABLES
        for (Table t : tables) {
            JButton btn = tableButtons.get(t.getTableNumber());
            btn.addActionListener(e -> openTable(t));
        }

        add(cardPanel, BorderLayout.CENTER);

        showTables();
    }

    private void showTables() {
        tablePanel.refresh();
        cardLayout.show(cardPanel, "TABLES");
    }

    private void openTable(Table table) {

        WaiterOrderPanel orderPanel = new WaiterOrderPanel(
                waiter,
                table,
                menuService,
                this::showTables  // back button action
        );

        String cardName = "ORDER_" + table.getTableNumber();
        cardPanel.add(orderPanel, cardName);
        cardLayout.show(cardPanel, cardName);
    }
}
