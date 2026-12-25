import java.util.Scanner;

// 學生
public class Student extends User {
    @Override
    public void displayMenu() {
        Scanner scanner = new Scanner(System.in);
        while(true) {
            // 顯示學生選單
            System.out.println("________________________________");
            System.out.println("學生選單，請輸入：");
            System.out.println("1. 註冊活動");
            System.out.println("2. 取消註冊");
            System.out.println("3. 查看所有活動");
            System.out.println("4. 查看已註冊活動");
            System.out.println("5. 退出程式");
            System.out.println("________________________________");
            
            String choice = scanner.nextLine().trim();
            EventHandler eventHandler = EventHandler.getInstance();
            switch (choice) {
                case "1":
                    System.out.println("請輸入要註冊的活動ID：");
                    String registerId = scanner.nextLine();
                    eventHandler.addParticipant(registerId, this.id);
                    break;
                case "2":
                    System.out.println("請輸入要取消註冊的活動ID：");
                    String cancelId = scanner.nextLine();
                    eventHandler.removeParticipant(cancelId, this.id);
                    break;
                case "3":
                    eventHandler.displayAllEvents();
                    break;
                case "4":
                    eventHandler.displayRegisteredEvents(this.id);
                    break;
                case "5":
                    System.out.println("退出程式。");
                    return;
                default:
                    System.out.println("無效的選項，請重新輸入。");
            }
        }
    }
}