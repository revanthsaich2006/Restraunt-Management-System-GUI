package service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import model.MenuItem;
import util.PathsUtil;

public class MenuService {
    private List<MenuItem> items = new ArrayList<>();

    public MenuService() {
        loadMenu();
    }

    public List<MenuItem> getItems() {
        return items;
    }

    // Pulls the latest menu data from the text file into our active list
    public void loadMenu() {
        items.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(PathsUtil.MENU_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Use our MenuItem helper to turn a text line back into a Java object
                MenuItem mi = MenuItem.fromCsv(line);
                if (mi != null) items.add(mi);
            }
        } catch (Exception e) {
            System.err.println("Error loading menu: " + e.getMessage());
        }
    }

    // Overwrites the menu file with the current list of items to keep changes permanent
    public void saveMenu() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PathsUtil.MENU_FILE))) {
            for (MenuItem mi : items) {
                pw.println(mi.toCsv());
            }
        } catch (Exception e) {
            System.err.println("Error saving menu: " + e.getMessage());
        }
    }
}