package YummyList;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

/** หน้า Admin จัดการเมนู (Add / Edit / Delete) */
public class AdminFrame extends JFrame {

    private final MenuManager   menuManager;
    private final MemberManager memberManager;

    private DefaultTableModel tableModel;
    private JTable menuTable;
    private JTextField idField, nameField, priceField, timeField;
    private JLabel formTitle;

    public AdminFrame(MenuManager men, MemberManager mm) {
        menuManager = men; memberManager = mm;
        setTitle("YummyList — Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BACKGROUND);

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.EAST);
        setVisible(true);
    }

    private JPanel buildTopBar() {
        UI.Btn logout = new UI.Btn("Logout", new Color(255,255,255,60), new Color(255,255,255,100));
        logout.setForeground(Color.WHITE); logout.setPreferredSize(new Dimension(90, 32));
        logout.addActionListener(e -> { dispose(); new LoginFrame(memberManager, menuManager); });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false); right.add(logout);

        JPanel bar = UI.topBar("🔧  Admin Panel", right);
        bar.setBackground(UI.DANGER);
        return bar;
    }

    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UI.BACKGROUND); p.setBorder(new EmptyBorder(16, 16, 16, 8));
        p.add(UI.title("All Menus"), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID","Name","Price (฿)","Cook Time (min)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(tableModel);
        UI.styleTable(menuTable);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getSelectionModel().addListSelectionListener(e -> loadSelectedToForm());
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        refreshTable();
        p.add(UI.scroll(menuTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UI.BACKGROUND);
        outer.setBorder(new EmptyBorder(16, 8, 16, 16));
        outer.setPreferredSize(new Dimension(260, 0));

        UI.Card card = new UI.Card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.gridx = 0;
        c.insets = new Insets(5, 4, 5, 4);

        formTitle = new JLabel("Add New Menu");
        formTitle.setFont(UI.F_TITLE); formTitle.setForeground(UI.PRIMARY);

        idField = UI.field(); nameField = UI.field();
        priceField = UI.field(); timeField = UI.field();

        Object[] rows = {formTitle, "Menu ID", idField, "Name", nameField,
                         "Price (฿)", priceField, "Cook Time (min)", timeField};
        for (int i = 0; i < rows.length; i++) {
            c.gridy = i;
            c.insets = new Insets(i == 0 ? 0 : 5, 4, 5, 4);
            card.add(rows[i] instanceof String ? UI.label((String) rows[i]) : (java.awt.Component) rows[i], c);
        }

        UI.Btn btnAdd = UI.btnPrimary("Add Menu"), btnEdit = UI.btnSuccess("Save Edit"),
               btnDel = UI.btnDanger("Delete"),   btnClr  = UI.btnGray("Clear");
        for (UI.Btn b : new UI.Btn[]{btnAdd, btnEdit, btnDel, btnClr})
            b.setPreferredSize(new Dimension(0, UI.BTN_H));

        btnAdd .addActionListener(e -> doAdd());
        btnEdit.addActionListener(e -> doEdit());
        btnDel .addActionListener(e -> doDelete());
        btnClr .addActionListener(e -> clearForm());

        int[] btnGridY = {9, 10, 11, 12};
        UI.Btn[] btns = {btnAdd, btnEdit, btnDel, btnClr};
        for (int i = 0; i < btns.length; i++) {
            c.gridy = btnGridY[i]; c.insets = new Insets(i == 0 ? 8 : 4, 4, 4, 4);
            card.add(btns[i], c);
        }

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ===== Logic =====

    private void refreshTable() {
        tableModel.setRowCount(0);
        menuManager.getAllMenus().forEach(m -> tableModel.addRow(new Object[]{
                m.getId(), m.getName(), String.format("%.2f", m.getPrice()), m.getCookTime()
        }));
    }

    private void loadSelectedToForm() {
        int row = menuTable.getSelectedRow();
        if (row < 0) return;
        int id = (Integer) tableModel.getValueAt(row, 0);
        Menu m = menuManager.getMenuById(id);
        if (m == null) return;
        idField.setText(String.valueOf(m.getId()));
        nameField.setText(m.getName());
        priceField.setText(String.valueOf(m.getPrice()));
        timeField.setText(String.valueOf(m.getCookTime()));
        formTitle.setText("Edit Menu");
    }

    private void doAdd() {
        try {
            boolean ok = menuManager.addMenu(new Menu(
                    Integer.parseInt(idField.getText().trim()), nameField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()), Integer.parseInt(timeField.getText().trim())));
            if (ok) { success("Menu added!"); refreshTable(); clearForm(); }
            else      error("ID already exists.");
        } catch (NumberFormatException e) { error("Please enter valid numbers."); }
    }

    private void doEdit() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            boolean ok = menuManager.editMenu(id, nameField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()), Integer.parseInt(timeField.getText().trim()));
            if (ok) { success("Menu updated!"); refreshTable(); clearForm(); }
            else      error("Menu ID " + id + " not found.");
        } catch (NumberFormatException e) { error("Please enter valid numbers."); }
    }

    private void doDelete() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            if (JOptionPane.showConfirmDialog(this, "Delete menu ID " + id + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (menuManager.deleteMenu(id)) { success("Menu deleted!"); refreshTable(); clearForm(); }
                else error("Menu ID " + id + " not found.");
            }
        } catch (NumberFormatException e) { error("Please select or enter a Menu ID."); }
    }

    private void clearForm() {
        idField.setText(""); nameField.setText(""); priceField.setText(""); timeField.setText("");
        menuTable.clearSelection(); formTitle.setText("Add New Menu");
    }

    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
}
