import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // 若無users.txt和events.txt，則建立空檔案
        Path usersPath = Path.of("users.txt");
        Path eventsPath = Path.of("events.txt");
        if (Files.notExists(usersPath)) {
            try {
                Files.writeString(usersPath, "", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (Files.notExists(eventsPath)) {
            try {
                Files.writeString(eventsPath, "", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 使用者輸入id以登入
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("請輸入使用者ID以登入：");
        String userId = scanner.nextLine().trim();

        // 若找不到使用者就叫他重新輸入
        while((login(userId) == null)) {
            System.out.println("找不到使用者，請重新輸入ID：");
            userId = scanner.nextLine().trim();
        }

        // 從users.txt讀取使用者資料，並根據第三欄為student或organizer建立物件
        User user = login(userId);

        // 顯示使用者選單
        System.out.println("歡迎，" + user.name + "！");
        user.displayMenu();
    }

    // Login邏輯: 根據輸入的ID從users.txt中查找對應的使用者資料，並建立相應的學生或主辦者物件
    private static User login(String userId) {
        try (Scanner scanner = new Scanner(new File("users.txt"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                if (parts[0].equals(userId)) {
                    String name = parts[1];
                    String role = parts[2];
                    if (role.equalsIgnoreCase("student")) {
                        Student student = new Student();
                        student.id = userId;
                        student.name = name;
                        return student;
                    } else if (role.equalsIgnoreCase("organizer")) {
                        Organizer organizer = new Organizer();
                        organizer.id = userId;
                        organizer.name = name;
                        return organizer;
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("找不到使用者資料檔案。");
        }
        return null; // 若找不到使用者，回傳null
    }
}
