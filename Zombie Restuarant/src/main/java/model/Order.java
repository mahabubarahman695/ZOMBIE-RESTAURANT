package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class Order {
    private final List<MenuItem> items = new ArrayList<>();

    public void addItem(MenuItem item) {
        items.add(item);
    }

    public List<MenuItem> getItems() {
        return new ArrayList<>(items);
    }

    public int getTotalPrice() {
        int total = 0;
        for (MenuItem item : items) {
            total += item.getPrice();
        }
        return total;
    }

    public boolean matches(List<MenuItem> tray) {
        return sortedNames(items).equals(sortedNames(tray));
    }

    private static List<String> sortedNames(List<MenuItem> list) {
        List<String> names = new ArrayList<>();
        for (MenuItem item : list) {
            names.add(item.getName());
        }
        Collections.sort(names);
        return names;
    }

    public static String describe(List<MenuItem> list) {
        if (list.isEmpty()) {
            return "(nothing yet)";
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (MenuItem item : list) {
            counts.merge(item.getName(), 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(entry.getValue()).append("x ").append(entry.getKey());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return describe(items);
    }
}
