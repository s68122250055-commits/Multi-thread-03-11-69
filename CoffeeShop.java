public class CoffeeShop {
    public static void main(String[] args) {
        CoffeeMachine machine = new CoffeeMachine();

        // เพิ่มจำนวนเมนูเป็น 10 รายการ
        for (int i = 1; i <= 10; i++) {
            new Thread(new CoffeeMaker("Menu-" + i, machine), "Thread-" + i).start();
        }

        // โจทย์ข้อ 4
        System.out.println("End main");
    }
}