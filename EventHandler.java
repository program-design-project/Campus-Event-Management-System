import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EventHandler {
    // 建構子 單例
    private static EventHandler instance = null;
    private EventHandler() {
    }
    public static EventHandler getInstance() {
        if (instance == null) {
            instance = new EventHandler();
        }
        return instance;
    }

    // 檢查活動資訊是否有效
    boolean isValid(String id, String title, String location, String time, int capacity) {
        
        return id != null && !id.trim().isEmpty() &&
               title != null && !title.trim().isEmpty() &&
               location != null && !location.trim().isEmpty() &&
               time != null && !time.trim().isEmpty() &&
               capacity > 0;
    }

    // event.txt檔案格式：id,title,location,time,capacity,organizerId,participantId1;participantId2;...
    
    // 新增活動至event.txt
    void addEvent(String id, String title, String location, String time, int capacity, String organizerId) {
        // 若資料有效，則將活動資訊寫入event.txt
        if (isValid(id, title, location, time, capacity)) {
            try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
                // 讀取現有活動資訊
                List<String> lines = new ArrayList<>();
                while (scanner.hasNextLine()) {
                    lines.add(scanner.nextLine());
                }

                // 檢查是否已存在相同id的活動
                for (String line : lines) {
                    String[] parts = line.split(",");
                    if (parts[0].equals(id)) {
                        System.out.println("已經有相同ID的活動存在，請使用不同的ID。");
                        scanner.close();
                        return;
                    }
                }
                
                // 新增活動資訊
                try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                    writer.write(id + "," + title + "," + location + "," + time + "," + capacity + "," + organizerId + ",\n");
                    System.out.println("活動已成功新增。");
                }
            } catch (Exception e) {
                System.out.println("新增活動時發生錯誤：" + e.getMessage());
            }
        } else {
            System.out.println("請輸入有效的活動資訊。");
        }
    }
    // 編輯event.txt中指定id的活動資訊
    void editEvent(String id, String newTitle, String newLocation, String newTime, int newCapacity) {
        // 若資料有效，則將活動資訊寫入event.txt
        if (isValid(id, newTitle, newLocation, newTime, newCapacity)) {
            try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
                // 讀取現有活動資訊
                List<String> lines = new ArrayList<>();
                boolean found = false;
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    String[] parts = line.split(",");
                    // 處理participants欄位可能不存在的情況
                    if (parts.length <= 6) {
                        parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                    }
                    if (parts[0].equals(id)) {
                        // 編輯指定id的活動資訊
                        lines.add(id + "," + newTitle + "," + newLocation + "," + newTime + "," + newCapacity + "," + parts[5] + "," + parts[6]);
                        found = true;
                    } else {
                        lines.add(line);
                    }
                }
                scanner.close();

                if (!found) {
                    System.out.println("找不到指定ID的活動。");
                    return;
                }

                // 將更新後的活動資訊寫回event.txt
                try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                    for (String line : lines) {
                        writer.write(line + "\n");
                    }
                    System.out.println("活動已成功編輯。");
                }
            } catch (Exception e) {
                System.out.println("編輯活動時發生錯誤：" + e.getMessage());
            }
        } else {
            System.out.println("請輸入有效的活動資訊。");
        }
    }

    // 將某學生id加入指定活動的participants
    void addParticipant(String eventId, String studentId) {
        try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            // 讀取現有活動資訊
            List<String> lines = new ArrayList<>();
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");

                // 若活動的participants欄位中已經有該學生id或participants數量已達到capacity，則不再加入
                if (parts[0].equals(eventId)) {
                    // 處理participants欄位可能不存在的情況
                    if (parts.length <= 6) {
                        parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                    }
                    String participants = parts[6];
                    int capacity = Integer.parseInt(parts[4]);
                    int currentParticipantsCount = participants.isEmpty() ? 0 : participants.split(";").length;
                    if (participants.contains(studentId) || currentParticipantsCount >= capacity) {
                        System.out.println("無法加入活動，可能已經報名或活動已滿。");
                        scanner.close();
                        return;
                    }
                    // 將學生id加入participants
                    if (participants.isEmpty()) {
                        participants = studentId + ";";
                    } else {
                        participants += studentId + ";";
                    }
                    lines.add(parts[0] + "," + parts[1] + "," + parts[2] + "," + parts[3] + "," + parts[4] + "," + parts[5] + "," + participants);
                    found = true;
                } else {
                    lines.add(line);
                }
            }
            scanner.close();

            if (!found) {
                System.out.println("找不到指定ID的活動。");
                return;
            }

            // 將更新後的活動資訊寫回event.txt
            try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line + "\n");
                }
                System.out.println("已成功註冊活動。");
            }
        } catch (Exception e) {
            System.out.println("新增參加者時發生錯誤：" + e.getMessage());
        }
    }

    // 將某學生id從指定活動的participants移除
    void removeParticipant(String eventId, String studentId) {
        try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            // 讀取現有活動資訊
            List<String> lines = new ArrayList<>();
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                if (parts[0].equals(eventId)) {
                    // 處理participants欄位可能不存在的情況
                    if (parts.length <= 6) {
                        parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                    }
                    // 將學生id從participants移除，如果不存在則傳送提醒
                    String participants = parts[6];
                    if (!participants.contains(studentId)) {
                        System.out.println("該學生未報名此活動，無法取消註冊。");
                        scanner.close();
                        return;
                    }
                    // 將學生id從participants移除
                    participants = participants.replace(studentId + ";", "");
                    lines.add(parts[0] + "," + parts[1] + "," + parts[2] + "," + parts[3] + "," + parts[4] + "," + parts[5] + "," + participants);
                    found = true;
                } else {
                    lines.add(line);
                }
            }
            scanner.close();

            if (!found) {
                System.out.println("找不到指定ID的活動。");
                return;
            }

            // 將更新後的活動資訊寫回event.txt
            try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line + "\n");
                }
                System.out.println("已成功取消註冊活動。");
            }
        } catch (Exception e) {
            System.out.println("移除參加者時發生錯誤：" + e.getMessage());
        }
    }

    // 顯示所有活動資訊，用簡單的表格呈現，包含id、title、location、time、capacity、organizerId、participants
    void displayAllEvents() {
        try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            System.out.println("所有活動資訊：");
            System.out.println("ID\t標題\t地點\t時間\t人數\t主辦者\t參加者");
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                // 處理participants欄位可能不存在的情況
                if (parts.length <= 6) {
                    parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                }
                System.out.println(parts[0] + "\t" + parts[1] + "\t" + parts[2] + "\t" + parts[3] + "\t" + parts[4] + "\t" + parts[5] + "\t" + parts[6]);
            }
        } catch (Exception e) {
            System.out.println("顯示所有活動資訊時發生錯誤：" + e.getMessage());
        }
    }

    // 學生: 查看已註冊活動
    void displayRegisteredEvents(String studentId) {
        try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            System.out.println("已註冊活動資訊：");
            System.out.println("ID\t標題\t地點\t時間\t人數\t主辦者\t參加者");
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                // 處理participants欄位可能不存在的情況
                if (parts.length <= 6) {
                    parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                }
                String participants = parts[6];
                if (participants.contains(studentId)) {
                    System.out.println(parts[0] + "\t" + parts[1] + "\t" + parts[2] + "\t" + parts[3] + "\t" + parts[4] + "\t" + parts[5] + "\t" + participants);
                    found = true;
                }
            }
            if (!found) {
                System.out.println("尚未註冊任何活動。");
            }
        } catch (Exception e) {
            System.out.println("顯示已註冊活動資訊時發生錯誤：" + e.getMessage());
        }
    }

    // 主辦者: 查看自己建立的活動
    void displayOrganizerEvents(String organizerId) {
        try(Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            System.out.println("您建立的活動資訊：");
            System.out.println("ID\t標題\t地點\t時間\t人數\t主辦者\t參加者");
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",");
                // 處理participants欄位可能不存在的情況
                if (parts.length <= 6) {
                    parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                }
                if (parts[5].equals(organizerId)) {
                    System.out.println(parts[0] + "\t" + parts[1] + "\t" + parts[2] + "\t" + parts[3] + "\t" + parts[4] + "\t" + parts[5] + "\t" + parts[6]);
                    found = true;
                }
            }
            if (!found) {
                System.out.println("尚未建立任何活動。");
            }
        } catch (Exception e) {
            System.out.println("顯示自己建立的活動資訊時發生錯誤：" + e.getMessage());
        }
    }
}
