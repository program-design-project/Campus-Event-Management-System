import java.util.Scanner;
// 主辦者
public class Organizer extends User {
    @Override
    public void displayMenu() {
        Scanner scanner = new Scanner(System.in);
        while(true) {
            // 顯示主辦者選單
            System.out.println("________________________________");
            System.out.println("主辦者選單，請輸入：");
            System.out.println("1. 建立活動");
            System.out.println("2. 編輯活動");
            System.out.println("3. 查看所有活動");
            System.out.println("4. 查看已建立活動");
            System.out.println("5. 刪除以選取活動");
            System.out.println("6. 退出程式");
            System.out.println("________________________________");

            EventHandler eventHandler = EventHandler.getInstance();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.println("請輸入活動資訊（格式：id,title,location,time,capacity）：");
                    String eventInfo = scanner.nextLine();
                    String[] parts = eventInfo.split(",");
                    if (parts.length == 5) {
                        String id = parts[0];
                        String title = parts[1];
                        String location = parts[2];
                        String time = parts[3];
                        int capacity;
                        try {
                            capacity = Integer.parseInt(parts[4]);
                            
                            eventHandler.addEvent(id, title, location, time, capacity, this.id);
                        } catch (NumberFormatException e) {
                            System.out.println("人數限制必須是整數，請重新輸入。");
                        }
                    } else {
                        System.out.println("輸入格式錯誤，請重新輸入。");
                    }
                    break;
                case "2":
                    System.out.println("請輸入要編輯的活動ID：");
                    String editId = scanner.nextLine();
                    System.out.println("請輸入新的活動資訊（格式：title,location,time,capacity）：");
                    String newEventInfo = scanner.nextLine();
                    String[] newParts = newEventInfo.split(",");
                    if (newParts.length == 4) {
                        String newTitle = newParts[0];
                        String newLocation = newParts[1];
                        String newTime = newParts[2];
                        int newCapacity;
                        try {
                            newCapacity = Integer.parseInt(newParts[3]);
                            eventHandler.editEvent(editId, newTitle, newLocation, newTime, newCapacity);
                        } catch (NumberFormatException e) {
                            System.out.println("人數限制必須是整數，請重新輸入。");
                        }
                    } else {
                        System.out.println("輸入格式錯誤，請重新輸入。");
                    }
                    break;
                case "3":
                    eventHandler.displayAllEvents();
                    break;
                case "4":
                    eventHandler.displayOrganizerEvents(this.id);
                    break;
                case "5":
                    System.out.println("請輸入要刪除的活動ID：");
                    String deleteId = scanner.nextLine().trim();
                    eventHandler.deleteEvent(deleteId, this.id);
                    break;
                case "6":
                    System.out.println("退出程式。");
                    return;
                default:
                    System.out.println("無效的選項，請重新輸入。");
            }
        }
    }
}
