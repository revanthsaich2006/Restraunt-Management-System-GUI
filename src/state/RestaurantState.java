package state;

import java.util.ArrayList;
import java.util.List;

import model.Table;
import service.MenuService;

public class RestaurantState {

    private static RestaurantState instance;

    private List<Table> tables;
    private MenuService menuService;

    private RestaurantState() {

        // Initialize single shared list of 8 tables
        tables = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            tables.add(new Table(i));
        }

        // Shared menu service
        menuService = new MenuService();
    }

    public static RestaurantState getInstance() {
        if (instance == null) {
            instance = new RestaurantState();
        }
        return instance;
    }

    public List<Table> getTables() {
        return tables;
    }

    public MenuService getMenuService() {
        return menuService;
    }
}
