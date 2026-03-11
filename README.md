# แบบฝึกปฎิบัติMulti
**ข้อ 1 &2** การเพิ่มเมนูเป็น 10 รายการ และเปลี่ยนเป็นสุ่มเวลา `Math.random()*3000` จะทำให้เราเห็นปัญหาของการทำงานทับซ้อน (Race Condition) ชัดเจนขึ้นมาก ข้อความการชงและการเสร็จจะแสดงผลสลับกันมั่วไปหมด

### โค้ดที่ใช้ทำในข้อที่ 1&2
```java
import  java.util.concurrent.atomic.AtomicInteger;

  public  class  CoffeeMachine {
    // ใช้ AtomicInteger เพื่อให้นับจำนวนแก้วได้อย่างปลอดภัย
    private  AtomicInteger  totalCups  =  new  AtomicInteger(0);
    // ใส่คีย์เวิร์ด synchronized ที่ Method เพื่อป้องกัน Race Condition
    // อนุญาตให้เข้าใช้เมธอดนี้ได้ทีละ 1 Thread เท่านั้น
    public  synchronized  void  brew(String  menu) {
        System.out.println("กำลังใช้เครื่องชง: "  +  menu);
        try {

                // สุ่ม
               Thread.sleep((long)(Math.random() *  3000));
        } catch (InterruptedException  e) {}
         // นับจำนวนแก้วที่ชงเสร็จ
        int  cupCount  =  totalCups.incrementAndGet();
        System.out.println("เครื่องดื่มเสร็จ: "  +  menu  +  " (รวมทั้งหมด "  +  cupCount  +  " แก้ว)");
    }
}
```

```java
public  class  CoffeeShop {
     public  static  void  main(String[] args) {
        CoffeeMachine  machine  =  new  CoffeeMachine();
        
        // เพิ่มจำนวนเมนูเป็น 10 รายการ
        for (int  i  =  1; i  <=  10; i++) {
            new  Thread(new  CoffeeMaker("Menu-"  +  i, machine), "Thread-"  +  i).start();
        }

        // โจทย์ข้อ 4
        System.out.println("End main");

    }
}
```

**ข้อ 3** การทดลองเรียก `run()` แทน `start()` จะทำให้ปัญหาเครื่องชงซ้อนทับกันหายไป แต่ผิดจุดประสงค์ของโจทย์ครับ เพราะมันจะกลายเป็นการจำกัดให้ระบบทำงานไปทีละคำสั่ง ไม่ใช่ Multi-thread

### โค้ดที่ใช้ในข้อ 3
```java
public class CoffeeMaker implements Runnable {
    private String menu;
    private CoffeeMachine machine;

    public CoffeeMaker(String menu, CoffeeMachine machine) {
        this.menu = menu;
        this.machine = machine;
    }

    @Override
    public void run() {
        machine.brew(menu);
    }
}
```

**ข้อ 4** เมื่อใส่ `System.out.println("End main")` ต่อท้าย คำนี้จะถูกปริ้นออกมาก่อนที่กาแฟแก้วแรกจะชงเสร็จด้วยซ้ำ เพราะ Main thread ทำงานคำสั่งของตัวเองจบไวมากและไม่ได้รอ Thread อื่นๆ

### โค้ดที่ใช้ในข้อ 4
```java
public class CoffeeShop {
    public static void main(String[] args) {
        CoffeeMachine machine = new CoffeeMachine();

        // เพิ่มจำนวนเมนูเป็น 10 รายการตามโจทย์ข้อ 1
        for (int i = 1; i <= 10; i++) {
            new Thread(new CoffeeMaker("Menu-" + i, machine), "Thread-" + i).start();
        }

        // ข้อความตามโจทย์ข้อ 4
        System.out.println("End main");
    }
}
```

**ข้อ 5** การแก้ปัญหาโดยใช้ `synchronized` และ `AtomicInteger` เราต้องเพิ่ม `synchronized` เพื่อล็อคเมธอดให้ใช้เครื่องชงกาแฟได้ทีละ 1 Thread และใช้ `AtomicInteger` เพื่อนับจำนวนแก้วทั้งหมดที่ชงเสร็จอย่างปลอดภัยในสภาพแวดล้อมแบบ Multi-thread นี่คือโค้ดตัวอย่างการแก้ปัญหาครับ

### โค้ดที่ใช้ในข้อ 5
```java
import java.util.concurrent.atomic.AtomicInteger;

public class CoffeeMachine {
    // ใช้ AtomicInteger เพื่อให้นับจำนวนแก้วได้อย่างปลอดภัย
    private AtomicInteger totalCups = new AtomicInteger(0);

    // ใส่คีย์เวิร์ด synchronized ที่ Method เพื่อป้องกัน Race Condition
    // อนุญาตให้เข้าใช้เมธอดนี้ได้ทีละ 1 Thread เท่านั้น
    public synchronized void brew(String menu) {
        System.out.println("กำลังใช้เครื่องชง: " + menu);
        try {
            // สุ่มเวลาตามโจทย์ข้อ 2
            Thread.sleep((long)(Math.random() * 3000));
        } catch (InterruptedException e) {}
        
        // นับจำนวนแก้วที่ชงเสร็จ
        int cupCount = totalCups.incrementAndGet(); 
        System.out.println("เครื่องดื่มเสร็จ: " + menu + " (รวมทั้งหมด " + cupCount + " แก้ว)");
    }
}
```
### ผลลัพธ์การ Run โค้ด
```
End main
กำลังใช้เครื่องชง: Menu-1
เครื่องดื่มเสร็จ: Menu-1 (รวมทั้งหมด 1 แก้ว)
กำลังใช้เครื่องชง: Menu-10
เครื่องดื่มเสร็จ: Menu-10 (รวมทั้งหมด 2 แก้ว)
กำลังใช้เครื่องชง: Menu-8
เครื่องดื่มเสร็จ: Menu-8 (รวมทั้งหมด 3 แก้ว)
กำลังใช้เครื่องชง: Menu-9
เครื่องดื่มเสร็จ: Menu-9 (รวมทั้งหมด 4 แก้ว)
กำลังใช้เครื่องชง: Menu-7
เครื่องดื่มเสร็จ: Menu-7 (รวมทั้งหมด 5 แก้ว)
กำลังใช้เครื่องชง: Menu-6
เครื่องดื่มเสร็จ: Menu-6 (รวมทั้งหมด 6 แก้ว)
กำลังใช้เครื่องชง: Menu-5
เครื่องดื่มเสร็จ: Menu-5 (รวมทั้งหมด 7 แก้ว)
กำลังใช้เครื่องชง: Menu-4
เครื่องดื่มเสร็จ: Menu-4 (รวมทั้งหมด 8 แก้ว)
กำลังใช้เครื่องชง: Menu-3
เครื่องดื่มเสร็จ: Menu-3 (รวมทั้งหมด 9 แก้ว)
กำลังใช้เครื่องชง: Menu-2
เครื่องดื่มเสร็จ: Menu-2 (รวมทั้งหมด 10 แก้ว)
```
