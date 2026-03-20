package YummyList;

import Interface.Manageable;

import java.io.*;
import java.util.*;

/** จัดการเมนูอาหาร: CRUD + บันทึก/โหลดจากไฟล์ */
public class MenuManager implements Manageable {
    private final List<Menu> menus      = new ArrayList<>();
    private static final String FILE    = "menu.txt";

    public MenuManager() {
        loadFromFile();
        if (menus.isEmpty()) { addDefaults(); saveToFile(); }
    }

    // ===== Manageable =====

    @Override public boolean addMenu(Menu m) {
        if (getMenuById(m.getId()) != null) return false;
        menus.add(m); saveToFile(); return true;
    }

    @Override public boolean editMenu(int id, String name, double price, int cookTime) {
        Menu m = getMenuById(id);
        if (m == null) return false;
        m.setName(name); m.setPrice(price); m.setCookTime(cookTime);
        saveToFile(); return true;
    }

    @Override public boolean deleteMenu(int id) {
        boolean removed = menus.removeIf(m -> m.getId() == id);
        if (removed) saveToFile();
        return removed;
    }

    @Override public String getMenuDisplay() {
        StringBuilder sb = new StringBuilder("=========== YUMMY LIST MENU ===========\n\n");
        sb.append(String.format("%-4s %-18s %-10s %-10s\n", "ID","Name","Price","Time(min)"));
        sb.append("--------------------------------------------------\n");
        menus.forEach(m -> sb.append(String.format("%-4d %-18s %-10.2f %-10d\n",
                m.getId(), m.getName(), m.getPrice(), m.getCookTime())));
        return sb.append("\nPlease enter Menu ID to order.").toString();
    }

    // ===== Helpers =====

    public Menu getMenuById(int id) {
        return menus.stream().filter(m -> m.getId() == id).findFirst().orElse(null);
    }

    public List<Menu> getAllMenus() { return menus; }

    // ===== File I/O =====

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            menus.forEach(m -> pw.println(m));
        } catch (IOException e) { System.out.println("Error saving menus"); }
    }

    public void loadFromFile() {
        menus.clear();
        try (Scanner sc = new Scanner(new File(FILE))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue; // ข้ามบรรทัดว่าง
                String[] d = line.split(",");
                if (d.length < 3) continue;   // ข้ามบรรทัดที่ข้อมูลไม่ครบ
                menus.add(new Menu(Integer.parseInt(d[0].trim()), d[1].trim(),
                        Double.parseDouble(d[2].trim()),
                        d.length >= 4 ? Integer.parseInt(d[3].trim()) : 10));
            }
        } catch (FileNotFoundException e) { System.out.println("Menu file not found"); }
    }

    private void addDefaults() {
        int[][] data = {{1,50,10},{2,60,12},{3,80,15},{4,70,18},{5,40,8},
                {6,90,20},{7,85,14},{8,120,25},{9,100,16},{10,150,30},{11,35,5},{12,45,3}};
        String[] names = {"Fried Rice","Pad Thai","Tom Yum","Green Curry","Som Tam",
                "Grilled Chicken","Burger","Pizza","Spaghetti","Steak","Ice Cream","Coffee"};
        for (int i = 0; i < names.length; i++)
            menus.add(new Menu(data[i][0], names[i], data[i][1], data[i][2]));
    }
}