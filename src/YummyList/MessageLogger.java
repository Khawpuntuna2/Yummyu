package YummyList;

import java.io.*;

/** บันทึก Receipt ลงไฟล์ message.txt แบบ append */
public class MessageLogger {
    private static final String FILE = "message.txt";

    public static void save(String message) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE, true))) {
            pw.println(message);
            pw.println("=================================");
        } catch (IOException e) {
            System.out.println("Error saving message: " + e.getMessage());
        }
    }
}
