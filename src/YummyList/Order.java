package YummyList;

import Interface.Orderable;

import java.util.ArrayList;

/** เก็บรายการสั่งอาหารทั้งหมดใน 1 session */
public class Order implements Orderable {

    private record Item(Menu menu, int qty) {}  // Java 16+ record แทน inner class

    private final ArrayList<Item> items = new ArrayList<>();

    @Override public void addItem(Menu menu, int qty) { items.add(new Item(menu, qty)); }

    @Override public double calculateTotal() {
        return items.stream().mapToDouble(i -> i.menu().getPrice() * i.qty()).sum();
    }

    @Override public int calculateCookTime() {
        return items.stream().mapToInt(i -> i.menu().getCookTime() * i.qty()).sum();
    }

    @Override public String getOrderSummary() {
        StringBuilder sb = new StringBuilder("========= ORDER LIST =========\n");
        for (Item i : items)
            sb.append(i.menu().getName()).append(" x ").append(i.qty())
              .append(" = ").append(i.menu().getPrice() * i.qty()).append("\n");
        return sb.append("===============================").toString();
    }
}
