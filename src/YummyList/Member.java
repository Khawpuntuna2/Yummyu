package YummyList;

import Interface.Pointable;

/** เก็บข้อมูล username, password, และแต้มสะสมของสมาชิก */
public class Member implements Pointable {
    private final String username;
    private final String password;
    private int points;

    public Member(String username, String password, int points) {
        this.username = username;
        this.password = password;
        this.points   = points;
    }

    public String  getUsername()              { return username; }
    public boolean checkPassword(String pass) { return password.equals(pass); }

    @Override public int  getPoints()          { return points; }
    @Override public void addPoints(int amount){ points += amount; }

    @Override public String toString() { return username + "," + password + "," + points; }
}
