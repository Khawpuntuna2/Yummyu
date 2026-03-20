package Interface;

import YummyList.Member;

/**
 * สำหรับ MemberManager - สมัคร/เข้าสู่ระบบ
 */
public interface Authenticatable {
    void register(String user, String pass);

    Member login(String user, String pass);

    void saveToFile();

    void loadFromFile();
}
