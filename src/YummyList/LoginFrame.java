package YummyList;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/** หน้า Login / Register / Admin Login */
public class LoginFrame extends JFrame {

    private final MemberManager memberManager;
    private final MenuManager   menuManager;

    private JTextField    loginUser, regUser, adminUser;
    private JPasswordField loginPass, regPass, regConfirm, adminPass;

    private static final String ADMIN_USER = "admin", ADMIN_PASS = "1234";

    public LoginFrame(MemberManager mm, MenuManager men) {
        this.memberManager = mm; this.menuManager = men;
        setTitle("YummyList");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UI.BACKGROUND);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(UI.PRIMARY);
        header.setBorder(new EmptyBorder(22, 0, 22, 0));
        JLabel logo = new JLabel("🍜 YummyList", SwingConstants.CENTER);
        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        JLabel tag = new JLabel("Order your favorite food!", SwingConstants.CENTER);
        tag.setFont(UI.F_BODY); tag.setForeground(new Color(255, 220, 200));
        header.add(logo); header.add(tag);
        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UI.F_BOLD);
        tabs.setBorder(new EmptyBorder(16, 16, 16, 16));
        tabs.addTab("  Login  ",    buildLoginTab());
        tabs.addTab("  Register  ", buildRegisterTab());
        tabs.addTab("  Admin  ",    buildAdminTab());
        add(tabs, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel buildLoginTab() {
        loginUser = UI.field(); loginPass = UI.password();
        UI.Btn btn = UI.btnPrimary("Login");
        btn.setPreferredSize(new Dimension(0, UI.BTN_H));
        btn.addActionListener(e -> doMemberLogin());
        loginPass.addActionListener(e -> doMemberLogin());
        return form(new Object[]{"Username", loginUser, "Password", loginPass, null, btn});
    }

    private JPanel buildRegisterTab() {
        regUser = UI.field(); regPass = UI.password(); regConfirm = UI.password();
        UI.Btn btn = UI.btnSuccess("Create Account");
        btn.setPreferredSize(new Dimension(0, UI.BTN_H));
        btn.addActionListener(e -> doRegister());
        return form(new Object[]{"Username", regUser, "Password", regPass, "Confirm Password", regConfirm, null, btn});
    }

    private JPanel buildAdminTab() {
        adminUser = UI.field(); adminPass = UI.password();
        UI.Btn btn = UI.btnDanger("Admin Login");
        btn.setPreferredSize(new Dimension(0, UI.BTN_H));
        btn.addActionListener(e -> doAdminLogin());
        adminPass.addActionListener(e -> doAdminLogin());
        return form(new Object[]{"Admin Username", adminUser, "Admin Password", adminPass, null, btn});
    }

    /** สร้าง form panel จาก array สลับ label/component (null = spacer) */
    private JPanel form(Object[] rows) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UI.BACKGROUND);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.gridx = 0;
        for (int i = 0; i < rows.length; i++) {
            c.gridy = i;
            c.insets = (rows[i] == null) ? new Insets(12, 8, 6, 8) : new Insets(5, 8, 5, 8);
            p.add(rows[i] instanceof String ? UI.label((String) rows[i])
                    : rows[i] == null ? Box.createVerticalStrut(4)
                    : (Component) rows[i], c);
        }
        return p;
    }

    private void doMemberLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) { error("Please fill in all fields."); return; }
        Member m = memberManager.login(user, pass);
        if (m != null) { dispose(); new MemberFrame(m, memberManager, menuManager); }
        else { error("Invalid username or password."); loginPass.setText(""); }
    }

    private void doRegister() {
        String user = regUser.getText().trim();
        String pass = new String(regPass.getPassword());
        String conf = new String(regConfirm.getPassword());
        try{
            File file = new File("member.txt");
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()){
                String Line = scanner.nextLine();
                String[] data = Line.split(",");
                String name = data[0];
                if (name.equals(user)){ JOptionPane.showMessageDialog(this,"Username already taken!","warinng",JOptionPane.WARNING_MESSAGE);regUser.setText(""); regPass.setText(""); regConfirm.setText(""); return;}
            }
        }catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        if (user.isEmpty() || pass.isEmpty()) { error("Please fill in all fields."); return; }
        if (!pass.equals(conf)) { error("Passwords do not match."); return; }
        memberManager.register(user, pass);
        JOptionPane.showMessageDialog(this, "Account created! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
        regUser.setText(""); regPass.setText(""); regConfirm.setText("");
    }

    private void doAdminLogin() {
        String user = adminUser.getText().trim();
        String pass = new String(adminPass.getPassword());
        if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) { dispose(); new AdminFrame(menuManager, memberManager); }
        else { error("Invalid admin credentials."); adminPass.setText(""); }
    }

    private void error(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
