package YummyList;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * UI - รวมทุกอย่างที่เกี่ยวกับ UI theme และ component สำเร็จรูป
 * แทน AppTheme + UIComponents (2 ไฟล์เดิม)
 */
public class UI {

    // ===== สี =====
    static final Color PRIMARY      = new Color(255, 107, 53);
    static final Color PRIMARY_DARK = new Color(220, 80, 30);
    static final Color BACKGROUND   = new Color(245, 245, 245);
    static final Color SURFACE      = Color.WHITE;
    static final Color TEXT         = new Color(33, 33, 33);
    static final Color TEXT_GRAY    = new Color(117, 117, 117);
    static final Color SUCCESS      = new Color(76, 175, 80);
    static final Color DANGER       = new Color(244, 67, 54);
    static final Color BORDER       = new Color(224, 224, 224);
    static final Color ROW_ALT      = new Color(255, 248, 245);

    // ===== Font =====
    static final Font F_TITLE  = new Font("SansSerif", Font.BOLD,  22);
    static final Font F_BOLD   = new Font("SansSerif", Font.BOLD,  14);
    static final Font F_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    static final Font F_BTN    = new Font("SansSerif", Font.BOLD,  13);

    // ===== ขนาด =====
    static final int RADIUS = 12;
    static final int BTN_H  = 40;

    // ==================== BUTTON ====================

    /** ปุ่มโค้งมนพร้อม hover effect */
    static class Btn extends JButton {
        private final Color bg, hover;
        private boolean on;

        Btn(String text, Color bg, Color hover) {
            super(text);
            this.bg = bg; this.hover = hover;
            setOpaque(false); setContentAreaFilled(false);
            setBorderPainted(false); setFocusPainted(false);
            setFont(F_BTN); setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { on = true;  repaint(); }
                public void mouseExited (MouseEvent e) { on = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(on ? hover : bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), RADIUS, RADIUS));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static Btn btnPrimary(String t) { return new Btn(t, PRIMARY, PRIMARY_DARK); }
    static Btn btnSuccess(String t) { return new Btn(t, SUCCESS, new Color(46, 125, 50)); }
    static Btn btnDanger (String t) { return new Btn(t, DANGER,  new Color(198, 40, 40)); }
    static Btn btnGray   (String t) { return new Btn(t, new Color(158,158,158), new Color(117,117,117)); }

    // ==================== PANEL ====================

    /** Panel สีขาวโค้งมน */
    static class Card extends JPanel {
        Card() {
            setOpaque(false);
            setBorder(new EmptyBorder(20, 24, 20, 24));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(SURFACE);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), RADIUS, RADIUS));
            g2.dispose();
        }
    }

    // ==================== INPUT ====================

    static JTextField field() {
        JTextField f = new JTextField();
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    static JPasswordField password() {
        JPasswordField f = new JPasswordField();
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    static JLabel label(String text)  {
        JLabel l = new JLabel(text);
        l.setFont(F_BOLD); l.setForeground(TEXT);
        return l;
    }

    static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_TITLE); l.setForeground(TEXT);
        return l;
    }

    // ==================== TABLE ====================

    static void styleTable(JTable t) {
        t.setFont(F_BODY);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(255, 230, 220));
        t.setSelectionForeground(TEXT);
        t.setBackground(SURFACE);
        t.setFillsViewportHeight(true);

        // สลับสีแถว
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                return this;
            }
        });

        // Header สีส้ม ข้อความขาว (ต้องใช้ custom renderer ไม่งั้น L&F override)
        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(h.getWidth(), 42));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                l.setBackground(PRIMARY); l.setForeground(Color.WHITE);
                l.setFont(F_BTN); l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setOpaque(true);
                return l;
            }
        });
    }

    // ==================== SCROLL PANE ====================

    static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        return sp;
    }

    // ==================== TOP BAR ====================

    /** Top bar สีส้มพร้อม title และ panel ขวา */
    static JPanel topBar(String titleText, JPanel right) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel t = new JLabel(titleText);
        t.setFont(new Font("SansSerif", Font.BOLD, 20));
        t.setForeground(Color.WHITE);
        bar.add(t, BorderLayout.WEST);
        if (right != null) bar.add(right, BorderLayout.EAST);
        return bar;
    }
}
