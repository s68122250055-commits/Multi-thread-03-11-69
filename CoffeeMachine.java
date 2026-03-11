import java.util.concurrent.atomic.AtomicInteger;

public class CoffeeMachine {
    // ใช้ AtomicInteger เพื่อให้นับจำนวนแก้วได้อย่างปลอดภัย
    private AtomicInteger totalCups = new AtomicInteger(0);

    // ใส่คีย์เวิร์ด synchronized ที่ Method เพื่อป้องกัน Race Condition
    // อนุญาตให้เข้าใช้เมธอดนี้ได้ทีละ 1 Thread เท่านั้น
    public synchronized void brew(String menu) {
        System.out.println("กำลังใช้เครื่องชง: " + menu);
        try {
            // สุ่ม
            Thread.sleep((long)(Math.random() * 3000));
        } catch (InterruptedException e) {}
        
        // นับจำนวนแก้วที่ชงเสร็จ
        int cupCount = totalCups.incrementAndGet(); 
        System.out.println("เครื่องดื่มเสร็จ: " + menu + " (รวมทั้งหมด " + cupCount + " แก้ว)");
    }
}