package Interface;

/**
 * Interfaces - รวม interface ทั้งหมดของโปรแกรมไว้ในไฟล์เดียว
 * แทน Orderable, Manageable, Authenticatable, Pointable (4 ไฟล์เดิม)
 */


/** สำหรับ Member - แต้มสะสม */
public interface Pointable {
    int  getPoints();
    void addPoints(int amount);
}
