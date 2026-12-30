import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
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

    // [新增] 確保 events.txt 存在，避免讀取時發生 FileNotFoundException
    private void ensureFileExists() {
        Path eventsPath = Path.of("events.txt");
        if (Files.notExists(eventsPath)) {
            try {
                Files.writeString(eventsPath, "", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            } catch (Exception e) {
                System.out.println("建立 events.txt 失敗：" + e.getMessage());
            }
        }
    }

    // 檢查活動資訊是否有效（[修改] 額外排除逗號，避免破壞 CSV 欄位分隔）
    boolean isValid(String id, String title, String location, String time, int capacity) {
        return id != null && !id.trim().isEmpty() && !id.contains(",") &&
               title != null && !title.trim().isEmpty() && !title.contains(",") &&
               location != null && !location.trim().isEmpty() && !location.contains(",") &&
               time != null && !time.trim().isEmpty() && !time.contains(",") &&
               capacity > 0;
    }

    // event.txt檔案格式：id,title,location,time,capacity,organizerId,participantId1;participantId2;...

    // [新增] 將 participants 字串拆解為 List，避免 contains() 造成 ID 部分重疊誤判
    private List<String> parseParticipants(String raw) {
        List<String> list = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return list;
        }
        for (String token : raw.split(";")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                list.add(trimmed);
            }
        }
        return list;
    }

    // [新增] 讀取所有活動並封裝為 Event 物件清單（供 JavaFX TableView 顯示）
    public List<Event> getAllEvents() {
        ensureFileExists();
        List<Event> events = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                // 處理participants欄位可能不存在的情況
                if (parts.length <= 6) {
                    parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                }
                int capacity = Integer.parseInt(parts[4].trim());
                events.add(new Event(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3].trim(),
                        capacity,
                        parts[5].trim(),
                        parseParticipants(parts[6])
                ));
            }
        } catch (Exception e) {
            System.out.println("讀取活動資訊時發生錯誤：" + e.getMessage());
        }
        return events;
    }

    // [新增] 學生: 取得已註冊活動清單（供 JavaFX TableView 顯示）
    public List<Event> getRegisteredEvents(String studentId) {
        List<Event> result = new ArrayList<>();
        for (Event event : getAllEvents()) {
            if (event.hasParticipant(studentId)) {
                result.add(event);
            }
        }
        return result;
    }

    // [新增] 主辦者: 取得自己建立的活動清單（供 JavaFX TableView 顯示）
    public List<Event> getOrganizerEvents(String organizerId) {
        List<Event> result = new ArrayList<>();
        for (Event event : getAllEvents()) {
            if (event.getOrganizerId().equals(organizerId)) {
                result.add(event);
            }
        }
        return result;
    }

    // 新增活動至event.txt（[修改] 改為回傳結果訊息供 GUI 彈窗，並修正寫入時覆蓋舊資料的問題）
    public String addEvent(String id, String title, String location, String time, int capacity, String organizerId) {
        // 若資料有效，則將活動資訊寫入event.txt
        if (isValid(id, title, location, time, capacity)) {
            ensureFileExists();
            try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
                // 讀取現有活動資訊
                List<String> lines = new ArrayList<>();
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (!line.trim().isEmpty()) {
                        lines.add(line);
                    }
                }

                // 檢查是否已存在相同id的活動
                for (String line : lines) {
                    String[] parts = line.split(",");
                    if (parts[0].equals(id)) {
                        String msg = "錯誤：已經有相同ID的活動存在，請使用不同的ID。";
                        System.out.println(msg);
                        return msg;
                    }
                }

                // 新增活動資訊（[修改] 先加入 lines 再整批寫回，保留原本的所有活動）
                lines.add(id + "," + title + "," + location + "," + time + "," + capacity + "," + organizerId + ",");
                try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                    for (String line : lines) {
                        writer.write(line + "\n");
                    }
                    String msg = "成功：活動已成功新增。";
                    System.out.println(msg);
                    return msg;
                }
            } catch (Exception e) {
                String msg = "錯誤：新增活動時發生錯誤：" + e.getMessage();
                System.out.println(msg);
                return msg;
            }
        } else {
            String msg = "錯誤：請輸入有效的活動資訊。";
            System.out.println(msg);
            return msg;
        }
    }

    // 編輯event.txt中指定id的活動資訊（[修改] 回傳結果訊息供 GUI 彈窗，並檢查人數上限不可小於已報名人數）
    public String editEvent(String id, String newTitle, String newLocation, String newTime, int newCapacity) {
        // 若資料有效，則將活動資訊寫入event.txt
        if (isValid(id, newTitle, newLocation, newTime, newCapacity)) {
            ensureFileExists();
            try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
                // 讀取現有活動資訊
                List<String> lines = new ArrayList<>();
                boolean found = false;
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",");
                    // 處理participants欄位可能不存在的情況
                    if (parts.length <= 6) {
                        parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                    }
                    if (parts[0].equals(id)) {
                        // [新增] 檢查新的人數上限是否小於目前已報名人數
                        int currentCount = parseParticipants(parts[6]).size();
                        if (newCapacity < currentCount) {
                            String msg = "錯誤：新的人數上限不可小於目前已報名人數（" + currentCount + " 人）。";
                            System.out.println(msg);
                            return msg;
                        }
                        // 編輯指定id的活動資訊
                        lines.add(id + "," + newTitle + "," + newLocation + "," + newTime + "," + newCapacity + "," + parts[5] + "," + parts[6]);
                        found = true;
                    } else {
                        lines.add(line);
                    }
                }

                if (!found) {
                    String msg = "錯誤：找不到指定ID的活動。";
                    System.out.println(msg);
                    return msg;
                }

                // 將更新後的活動資訊寫回event.txt
                try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                    for (String line : lines) {
                        writer.write(line + "\n");
                    }
                    String msg = "成功：活動已成功編輯。";
                    System.out.println(msg);
                    return msg;
                }
            } catch (Exception e) {
                String msg = "錯誤：編輯活動時發生錯誤：" + e.getMessage();
                System.out.println(msg);
                return msg;
            }
        } else {
            String msg = "錯誤：請輸入有效的活動資訊。";
            System.out.println(msg);
            return msg;
        }
    }

    public String deleteEvent(String id,String organizerId){
            ensureFileExists();
            try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
                List<String> lines = new ArrayList<>();
                boolean found = false;
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",");
                    if (parts[0].equals(id)) {
                        if (!parts[5].equals(organizerId)) {
                            String msg = "錯誤：您只能刪除自己建立的活動。";
                            System.out.println(msg);
                            return msg;
                        }
                        found = true; // 找到目標且為本人建立，直接跳過不加入 lines（即刪除）
                    } else {
                        lines.add(line);
                    }
                }

                if (!found) {
                    String msg = "錯誤：找不到指定ID的活動。";
                    System.out.println(msg);
                    return msg;
                }

                try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                    for (String line : lines) {
                        writer.write(line + "\n");
                    }
                    String msg = "成功：活動已成功刪除。";
                    System.out.println(msg);
                    return msg;
                }
            } catch (Exception e) {
                String msg = "錯誤：刪除活動時發生錯誤：" + e.getMessage();
                System.out.println(msg);
                return msg;
            }
    }
    // 將某學生id加入指定活動的participants（[修改] 改用 List 精確比對學生 ID 並回傳訊息）
    public String addParticipant(String eventId, String studentId) {
        ensureFileExists();
        try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            // 讀取現有活動資訊
            List<String> lines = new ArrayList<>();
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");

                // 若活動的participants欄位中已經有該學生id或participants數量已達到capacity，則不再加入
                if (parts[0].equals(eventId)) {
                    // 處理participants欄位可能不存在的情況
                    if (parts.length <= 6) {
                        parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                    }
                    List<String> participantList = parseParticipants(parts[6]);
                    int capacity = Integer.parseInt(parts[4]);
                    if (participantList.contains(studentId) || participantList.size() >= capacity) {
                        String msg = "錯誤：無法加入活動，可能已經報名或活動已滿。";
                        System.out.println(msg);
                        return msg;
                    }
                    // 將學生id加入participants
                    participantList.add(studentId);
                    String participants = String.join(";", participantList) + ";";
                    lines.add(parts[0] + "," + parts[1] + "," + parts[2] + "," + parts[3] + "," + parts[4] + "," + parts[5] + "," + participants);
                    found = true;
                } else {
                    lines.add(line);
                }
            }

            if (!found) {
                String msg = "錯誤：找不到指定ID的活動。";
                System.out.println(msg);
                return msg;
            }

            // 將更新後的活動資訊寫回event.txt
            try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line + "\n");
                }
                String msg = "成功：已成功註冊活動。";
                System.out.println(msg);
                return msg;
            }
        } catch (Exception e) {
            String msg = "錯誤：新增參加者時發生錯誤：" + e.getMessage();
            System.out.println(msg);
            return msg;
        }
    }

    // 將某學生id從指定活動的participants移除（[修改] 改用 List 精確移除並回傳訊息）
    public String removeParticipant(String eventId, String studentId) {
        ensureFileExists();
        try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            // 讀取現有活動資訊
            List<String> lines = new ArrayList<>();
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts[0].equals(eventId)) {
                    // 處理participants欄位可能不存在的情況
                    if (parts.length <= 6) {
                        parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                    }
                    // 將學生id從participants移除，如果不存在則傳送提醒
                    List<String> participantList = parseParticipants(parts[6]);
                    if (!participantList.contains(studentId)) {
                        String msg = "錯誤：該學生未報名此活動，無法取消註冊。";
                        System.out.println(msg);
                        return msg;
                    }
                    // 將學生id從participants移除
                    participantList.remove(studentId);
                    String participants = participantList.isEmpty() ? "" : String.join(";", participantList) + ";";
                    lines.add(parts[0] + "," + parts[1] + "," + parts[2] + "," + parts[3] + "," + parts[4] + "," + parts[5] + "," + participants);
                    found = true;
                } else {
                    lines.add(line);
                }
            }

            if (!found) {
                String msg = "錯誤：找不到指定ID的活動。";
                System.out.println(msg);
                return msg;
            }

            // 將更新後的活動資訊寫回event.txt
            try (BufferedWriter writer = Files.newBufferedWriter(Path.of("events.txt"), StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line + "\n");
                }
                String msg = "成功：已成功取消註冊活動。";
                System.out.println(msg);
                return msg;
            }
        } catch (Exception e) {
            String msg = "錯誤：移除參加者時發生錯誤：" + e.getMessage();
            System.out.println(msg);
            return msg;
        }
    }

    // 顯示所有活動資訊，用簡單的表格呈現，包含id、title、location、time、capacity、organizerId、participants
    void displayAllEvents() {
        try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            System.out.println("所有活動資訊：");
            System.out.println("ID\t標題\t地點\t時間\t人數\t主辦者\t參加者");
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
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
        try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            System.out.println("已註冊活動資訊：");
            System.out.println("ID\t標題\t地點\t時間\t人數\t主辦者\t參加者");
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                // 處理participants欄位可能不存在的情況
                if (parts.length <= 6) {
                    parts = new String[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], ""};
                }
                String participants = parts[6];
                if (parseParticipants(participants).contains(studentId)) {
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
        try (Scanner scanner = new Scanner(new File("events.txt"), StandardCharsets.UTF_8)) {
            System.out.println("您建立的活動資訊：");
            System.out.println("ID\t標題\t地點\t時間\t人數\t主辦者\t參加者");
            boolean found = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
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
