package YummyList;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/** หน้าแสดง Receipt หลัง Checkout */
public class ReceiptFrame extends JFrame {

    public ReceiptFrame(Order order, double total, int cookTime, int earned,
                        Member member, MemberManager mm, MenuManager men) {
        setTitle("Receipt");
        setSize(380, 480); setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BACKGROUND);

        // Header สีเขียว
        JPanel header = new JPanel();
        header.setBackground(UI.SUCCESS);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("✅  Order Confirmed!", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Card รายละเอียด
        UI.Card card = new UI.Card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // รายการอาหาร
        String items = order.getOrderSummary()
                .replace("========= ORDER LIST =========\n", "")
                .replace("===============================", "").trim();
        JTextArea area = new JTextArea(items);
        area.setFont(UI.F_BODY); area.setEditable(false);
        area.setOpaque(false); area.setForeground(UI.TEXT);
        card.add(area);
        card.add(Box.createVerticalStrut(10));
        card.add(separator());
        card.add(Box.createVerticalStrut(10));

        // สรุป
        card.add(row("Total After Discount:", String.format("฿ %.2f", total)));
        card.add(row("Cook Time:", cookTime + " min"));
        card.add(row("Earned Points (5%):", "+ " + earned + " pts"));
        card.add(row("Total Points:", "⭐ " + member.getPoints() + " pts"));

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UI.BACKGROUND);
        add(scroll, BorderLayout.CENTER);

        // บันทึก Receipt
        MessageLogger.save(
            "========== RECEIPT ==========\n" + order.getOrderSummary() +
            "\nTotal After Discount: " + total + "\nCook Time: " + cookTime +
            " minutes\nEarned Points: " + earned + "\nTotal Points: " + member.getPoints() +
            "\n=============================");

        // ปุ่ม Order Again
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(UI.BACKGROUND); footer.setBorder(new EmptyBorder(8, 0, 12, 0));
        UI.Btn btn = UI.btnPrimary("Order Again");
        btn.setPreferredSize(new Dimension(160, UI.BTN_H));
        btn.addActionListener(e -> { dispose(); new MemberFrame(member, mm, men); });
        footer.add(btn);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel row(String label, String value) {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false);
        p.setBorder(new EmptyBorder(3, 0, 3, 0));
        JLabel l = new JLabel(label); l.setFont(UI.F_BODY); l.setForeground(UI.TEXT_GRAY);
        JLabel v = new JLabel(value); v.setFont(UI.F_BOLD);
        p.add(l, BorderLayout.WEST); p.add(v, BorderLayout.EAST);
        return p;
    }

    private JSeparator separator() {
        JSeparator s = new JSeparator();
        s.setForeground(UI.BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }
}
