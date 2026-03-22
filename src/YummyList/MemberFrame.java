package YummyList;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

/** หน้าสั่งอาหารของ Member — เมนูซ้าย ตะกร้าขวา */
public class MemberFrame extends JFrame {

    private final Member        member;
    private final MemberManager memberManager;
    private final MenuManager   menuManager;

    private DefaultTableModel menuModel, cartModel;
    private final ArrayList<Menu>    cartMenus = new ArrayList<>();
    private final ArrayList<Integer> cartQtys  = new ArrayList<>();
    private JLabel totalLabel, cookTimeLabel, topPointsLabel;
    private JSpinner qtySpinner;
    private JTable   menuTable;

    public MemberFrame(Member member, MemberManager mm, MenuManager men) {
        this.member = member; memberManager = mm; menuManager = men;
        setTitle("YummyList — " + member.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BACKGROUND);

        add(buildTopBar(), BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildMenuPanel(), buildCartPanel());
        split.setDividerLocation(530); split.setDividerSize(6); split.setBorder(null);
        add(split, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel buildTopBar() {
        topPointsLabel = new JLabel("⭐ " + member.getPoints() + " pts");
        topPointsLabel.setFont(UI.F_BOLD); topPointsLabel.setForeground(Color.WHITE);

        UI.Btn logout = new UI.Btn("Logout", new Color(255,255,255,60), new Color(255,255,255,100));
        logout.setForeground(Color.WHITE); logout.setPreferredSize(new Dimension(90, 32));
        logout.addActionListener(e -> { dispose(); new LoginFrame(memberManager, menuManager); });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false); right.add(topPointsLabel); right.add(logout);
        return UI.topBar("🍜 YummyList", right);
    }

    private JPanel buildMenuPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UI.BACKGROUND); p.setBorder(new EmptyBorder(16, 16, 16, 8));
        p.add(UI.title("Menu"), BorderLayout.NORTH);

        menuModel = new DefaultTableModel(new String[]{"ID","Name","Price (฿)","Time (min)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        UI.styleTable(menuTable);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        refreshMenuTable();
        p.add(UI.scroll(menuTable), BorderLayout.CENTER);

        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        qtySpinner.setPreferredSize(new Dimension(70, 36)); qtySpinner.setFont(UI.F_BODY);
        UI.Btn btnAdd = UI.btnPrimary("+ Add to Cart");
        btnAdd.setPreferredSize(new Dimension(140, UI.BTN_H));
        btnAdd.addActionListener(e -> addToCart());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false); bar.add(UI.label("Qty:")); bar.add(qtySpinner); bar.add(btnAdd);
        p.add(bar, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCartPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UI.BACKGROUND); p.setBorder(new EmptyBorder(16, 8, 16, 16));
        p.add(UI.title("Your Cart"), BorderLayout.NORTH);

        cartModel = new DefaultTableModel(new String[]{"Name","Qty","Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable cartTable = new JTable(cartModel);
        UI.styleTable(cartTable);
        p.add(UI.scroll(cartTable), BorderLayout.CENTER);
        p.add(buildSummary(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildSummary() {
        UI.Card card = new UI.Card();
        card.setLayout(new GridLayout(3, 2, 8, 6));

        card.add(UI.label("Total:"));
        totalLabel = new JLabel("฿ 0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setForeground(UI.PRIMARY);
        card.add(totalLabel);

        card.add(UI.label("Cook Time:"));
        cookTimeLabel = new JLabel("0 min");
        cookTimeLabel.setFont(UI.F_BOLD);
        card.add(cookTimeLabel);

        card.add(UI.label("Your Points:"));
        JLabel pts = new JLabel("⭐ " + member.getPoints());
        pts.setFont(UI.F_BOLD); card.add(pts);

        UI.Btn btnClear = UI.btnGray("Clear Cart"), btnCheckout = UI.btnPrimary("Checkout →");
        btnClear.setPreferredSize(new Dimension(0, UI.BTN_H));
        btnCheckout.setPreferredSize(new Dimension(0, UI.BTN_H));
        btnClear.addActionListener(e -> clearCart());
        btnCheckout.addActionListener(e -> doCheckout());

        JPanel btns = new JPanel(new GridLayout(1, 2, 8, 0));
        btns.setOpaque(false); btns.add(btnClear); btns.add(btnCheckout);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false); p.add(card, BorderLayout.CENTER); p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    // ===== Logic =====

    private void refreshMenuTable() {
        menuModel.setRowCount(0);
        menuManager.getAllMenus().forEach(m -> menuModel.addRow(new Object[]{
                m.getId(), m.getName(), String.format("%.2f", m.getPrice()), m.getCookTime()
        }));
    }

    private void addToCart() {
        int row = menuTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a menu item first."); return; }
        int id = (int) menuModel.getValueAt(row, 0);
        int qty = (int) qtySpinner.getValue();
        Menu selected = menuManager.getMenuById(id);
        if (selected == null) return;

        for (int i = 0; i < cartMenus.size(); i++) {
            if (cartMenus.get(i).getId() == id) {
                int newQty = cartQtys.get(i) + qty;
                cartQtys.set(i, newQty);
                cartModel.setValueAt(newQty, i, 1);
                cartModel.setValueAt(String.format("%.2f", selected.getPrice() * newQty), i, 2);
                refreshSummary(); return;
            }
        }
        cartMenus.add(selected); cartQtys.add(qty);
        cartModel.addRow(new Object[]{selected.getName(), qty, String.format("%.2f", selected.getPrice() * qty)});
        refreshSummary();
    }

    private void clearCart() {
        cartMenus.clear(); cartQtys.clear(); cartModel.setRowCount(0); refreshSummary();
    }

    private void refreshSummary() {
        double total = 0; int time = 0;
        for (int i = 0; i < cartMenus.size(); i++) {
            total += cartMenus.get(i).getPrice() * cartQtys.get(i);
            time  += cartMenus.get(i).getCookTime() * cartQtys.get(i);
        }
        totalLabel.setText(String.format("฿ %.2f", total));
        cookTimeLabel.setText(time + " min");
        topPointsLabel.setText("⭐ " + member.getPoints() + " pts");
    }

    private void doCheckout() {
        if (cartMenus.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!");
            return;
        }

        Order order = new Order();
        for (int i = 0; i < cartMenus.size(); i++) order.addItem(cartMenus.get(i), cartQtys.get(i));

        double total = order.calculateTotal();
        int usePoint = 0;
        if (member.getPoints() > 0) {
            while (true) {

                try {
                    usePoint = showPointsDialog(total);

                    if (usePoint == -1) return; // กดกากบาทหรือปิดหน้าต่าง = ยกเลิก Checkout

                    // เช็คเงื่อนไข
                    if (usePoint > member.getPoints()) {
                        // แบบ Warning (ไอคอนสามเหลี่ยมสีเหลือง)
                        JOptionPane.showMessageDialog(this,
                                "You don't have enough points \nYou only have " + member.getPoints() + " points!",
                                "Warning",
                                JOptionPane.WARNING_MESSAGE);
                        continue; // วนลูปใหม่
                    }
                    if (usePoint > (int) total) {
                        JOptionPane.showMessageDialog(this, "You can't use points over the price",
                                "Warning",
                                JOptionPane.WARNING_MESSAGE);
                        continue; // วนลูปใหม่
                    }

                    break; // ค่าถูกต้อง ออกจากลูป
                }catch (NumberFormatException e){
                    continue;
                }


            }
        }




        // คำนวณยอดหลังหักแต้มและบันทึก
        total -= usePoint;
        member.addPoints(-usePoint);
        int earned = (int) (total * 0.05);
        member.addPoints(earned);
        memberManager.saveToFile();

        new ReceiptFrame(order, total, order.calculateCookTime(), earned, member, memberManager, menuManager);
        clearCart();
        dispose();
    }

    private int showPointsDialog(double total) {
        JDialog dlg = new JDialog(this, "Use Your Points", true);
        dlg.setSize(340, 320);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(UI.BACKGROUND);

        // ส่วนหัว
        dlg.add(UI.topBar("⭐ Use Your Points", null), BorderLayout.NORTH);

        // สร้าง Spinner และดัก Key Typed (ห้ามพิมพ์ตัวอักษรตั้งแต่ต้น)
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
        spinner.setFont(UI.F_BODY);
        spinner.setPreferredSize(new Dimension(0, 36));

        JFormattedTextField txt = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        txt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                // อนุญาตเฉพาะตัวเลขและปุ่มลบ (Backspace)
                if (!(Character.isDigit(c) || c == java.awt.event.KeyEvent.VK_BACK_SPACE)) {
                    e.consume();
                }
            }
        });

        // ประกอบ UI Card
        UI.Card card = new UI.Card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.gridx = 0;
        c.insets = new Insets(4, 4, 4, 4);

        c.gridy = 0; card.add(infoRow("Your Points:", "⭐ " + member.getPoints() + " pts"), c);
        c.gridy = 1; card.add(infoRow("Order Total:", String.format("฿ %.2f", total)), c);
        c.gridy = 2; card.add(infoRow("Rate:", "1 pt = 1 ฿"), c);
        c.gridy = 3; card.add(new JSeparator(), c);
        c.gridy = 4; card.add(UI.label("Points to use:"), c);
        c.gridy = 5; card.add(spinner, c);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UI.BACKGROUND);
        body.setBorder(new javax.swing.border.EmptyBorder(12, 12, 4, 12));
        body.add(card);
        dlg.add(body, BorderLayout.CENTER);

        // ส่วนท้าย: ปุ่มกดและการวนรับค่า (Validation Only)
        int[] result = {-1};
        UI.Btn btnSkip = UI.btnGray("Skip"), btnOk = UI.btnPrimary("Confirm");

        btnSkip.addActionListener(e -> {
            result[0] = 0;
            dlg.dispose();
        });

        btnOk.addActionListener(e -> {
            try {
                // ยืนยันค่าที่พิมพ์ (ถ้าผู้ใช้ copy-paste ข้อความมาลง จะติด Exception ตรงนี้)
                spinner.commitEdit();
                result[0] = (Integer) spinner.getValue();
                dlg.dispose(); // ถ้าค่าถูกต้อง (เป็นตัวเลข) จะปิด Dialog ทันที
            } catch (Exception ex) {
                // แจ้งเตือน และ Dialog จะไม่ปิด (เปรียบเสมือนการวนรับค่าใหม่)
                JOptionPane.showMessageDialog(dlg, "กรุณากรอกตัวเลขให้ถูกต้อง!", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                spinner.setValue(0);
            }
        });

        JPanel footer = new JPanel(new GridLayout(1, 2, 8, 0));
        footer.setBackground(UI.BACKGROUND);
        footer.setBorder(new javax.swing.border.EmptyBorder(0, 12, 12, 12));
        footer.add(btnSkip); footer.add(btnOk);
        dlg.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
        return result[0];
    }

    private JPanel infoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false);
        JLabel l = new JLabel(label); l.setFont(UI.F_BODY); l.setForeground(UI.TEXT_GRAY);
        JLabel v = new JLabel(value); v.setFont(UI.F_BOLD);
        row.add(l, BorderLayout.WEST); row.add(v, BorderLayout.EAST);
        return row;
    }
}