package ui;

import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;

import enums.OrderStatus;
import model.Table;

public class WaiterTablePanel extends JPanel {

    private List<Table> tables;
    private Map<Integer, JButton> tableButtons;

    public WaiterTablePanel(List<Table> tables, Map<Integer, JButton> tableButtons) {
        this.tables = tables;
        this.tableButtons = tableButtons;
        setLayout(new GridLayout(4, 2, 10, 10));
        refresh();
    }

    public void refresh() {
        removeAll();
        for (Table t : tables) {
            JButton btn = tableButtons.get(t.getTableNumber());
            setColor(btn, t.getStatus());
            add(btn);
        }
        revalidate();
        repaint();
    }

    private void setColor(JButton btn, OrderStatus status) {
        if (status == OrderStatus.EMPTY)
            btn.setBackground(Color.GREEN);
        else if (status == OrderStatus.PREPARING)
            btn.setBackground(Color.RED);
        else if (status == OrderStatus.SERVED)
            btn.setBackground(Color.ORANGE);
    }
}
