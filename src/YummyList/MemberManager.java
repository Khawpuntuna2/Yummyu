package YummyList;

import Interface.Authenticatable;

import java.io.*;
import java.util.*;

/** จัดการสมาชิก: สมัคร, login, บันทึก/โหลดจากไฟล์ */
public class MemberManager implements Authenticatable {
    private final List<Member> members  = new ArrayList<>();
    private static final String FILE    = "member.txt";

    public static void save(String message) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE, true))) {
            pw.println(message);
            pw.println("");
        } catch (IOException e) {
            System.out.println("Error saving message: " + e.getMessage());
        }
    }

    public MemberManager() { loadFromFile(); }

    @Override public void register(String user, String pass) {
        members.add(new Member(user, pass, 0));
        saveToFile();
    }

    @Override public Member login(String user, String pass) {
        return members.stream()
                .filter(m -> m.getUsername().equals(user) && m.checkPassword(pass))
                .findFirst().orElse(null);
    }

    @Override public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            members.forEach(m -> pw.println(m));
        } catch (IOException e) { System.out.println("Error saving members"); }
    }

    @Override public void loadFromFile() {
        try (Scanner sc = new Scanner(new File(FILE))) {
            while (sc.hasNextLine()) {
                String[] d = sc.nextLine().split(",");
                members.add(new Member(d[0], d[1], Integer.parseInt(d[2])));
            }
        } catch (Exception e) { System.out.println("Member file not found"); }
    }
}
