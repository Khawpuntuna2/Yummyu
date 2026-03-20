package Interface;

import YummyList.Menu;

/**
 * สำหรับ Order - จัดการรายการสั่งอาหาร
 */
public interface Orderable {
    void addItem(Menu menu, int quantity);

    double calculateTotal();

    int calculateCookTime();

    String getOrderSummary();
}
