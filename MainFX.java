import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File; 
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;

public class MainFX extends Application {

    private Stage primaryStage;
    private final EventHandler eventHandler = EventHandler.getInstance();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        initDataFiles();

        primaryStage.setTitle("校園活動管理系統");
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(560);
        showLoginScene();
        primaryStage.show();
    }

    private void initDataFiles() {
        Path usersPath = Path.of("users.txt");
        Path eventsPath = Path.of("events.txt");
        try {
            if (Files.notExists(usersPath)) {
                Files.writeString(usersPath, "", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            }
            if (Files.notExists(eventsPath)) {
                Files.writeString(eventsPath, "", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "初始化失敗", "無法建立資料檔案：" + e.getMessage());
        }
    }

    // 依 users.txt 驗證並建立 Student 或 Organizer 物件
    private User login(String userId) {
        try (Scanner scanner = new Scanner(new File("users.txt"), StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 3 && parts[0].trim().equals(userId)) {
                    String name = parts[1].trim();
                    String role = parts[2].trim();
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
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "讀取失敗", "找不到或無法讀取 users.txt。");
        }
        return null;
    }

    // ==================== 登入畫面 ====================
    private void showLoginScene() {
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36, 40, 36, 40));
        card.setMaxWidth(400);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E2E8F0;" +
                "-fx-border-radius: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.08), 18, 0, 0, 4);"
        );

        Label titleLabel = new Label("校園活動管理系統");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        Label subtitleLabel = new Label("請輸入使用者 ID 以登入系統");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");

        TextField idField = new TextField();
        idField.setPromptText("輸入使用者 ID（例如：a01 或 b01）");
        idField.setPrefHeight(40);
        idField.setStyle("-fx-font-size: 14px; -fx-background-radius: 6;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);

        Button loginButton = new Button("登入");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(40);
        loginButton.setDefaultButton(true);
        loginButton.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        Label hintLabel = new Label("預設測試帳號：學生 a01 / 主辦者 b01");
        hintLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");

        loginButton.setOnAction(e -> {
            String userId = idField.getText().trim();
            if (userId.isEmpty()) {
                errorLabel.setText("請先輸入使用者 ID。");
                errorLabel.setManaged(true);
                errorLabel.setVisible(true);
                return;
            }
            User user = login(userId);
            if (user == null) {
                errorLabel.setText("找不到使用者 ID「" + userId + "」，請重新輸入。");
                errorLabel.setManaged(true);
                errorLabel.setVisible(true);
            } else {
                showDashboardScene(user);
            }
        });

        card.getChildren().addAll(titleLabel, subtitleLabel, idField, errorLabel, loginButton, hintLabel);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #F1F5F9;");
        root.setPadding(new Insets(24));

        primaryStage.setScene(new Scene(root, 960, 620));
    }

    // ==================== 主儀表板 ====================
    private void showDashboardScene(User user) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F8FAFC;");

        boolean isOrganizer = user instanceof Organizer;
        String roleText = isOrganizer ? "主辦者" : "學生";
        String badgeColor = isOrganizer ? "#7C3AED" : "#0284C7";

        // 頂部導覽列
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        Label appTitle = new Label("校園活動管理系統");
        appTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label roleBadge = new Label(roleText);
        roleBadge.setStyle(
                "-fx-background-color: " + badgeColor + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 10 3 10;" +
                "-fx-background-radius: 12;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("歡迎，" + user.name + "（" + user.id + "）");
        userLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #334155;");

        Button logoutBtn = new Button("登出");
        logoutBtn.setStyle(
                "-fx-background-color: #F1F5F9;" +
                "-fx-text-fill: #334155;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 6 14 6 14;"
        );
        logoutBtn.setOnAction(e -> showLoginScene());

        header.getChildren().addAll(appTitle, roleBadge, spacer, userLabel, logoutBtn);
        root.setTop(header);

        // 依角色載入對應主內容
        if (user instanceof Student) {
            root.setCenter(buildStudentView((Student) user));
        } else if (user instanceof Organizer) {
            root.setCenter(buildOrganizerView((Organizer) user));
        }

        primaryStage.setScene(new Scene(root, 960, 620));
    }

    // ==================== 學生介面 ====================
    private TabPane buildStudentView(Student student) {
        TableView<Event> allEventsTable = createEventTable(student.id);
        TableView<Event> registeredTable = createEventTable(student.id);

        Runnable refresh = () -> {
            allEventsTable.setItems(FXCollections.observableArrayList(eventHandler.getAllEvents()));
            registeredTable.setItems(FXCollections.observableArrayList(eventHandler.getRegisteredEvents(student.id)));
        };
        refresh.run();

        // 分頁 1：所有活動
        Button registerBtn = createPrimaryButton("報名選取的活動");
        registerBtn.setOnAction(e -> {
            Event selected = allEventsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "未選取活動", "請先在表格中點選一個活動。");
                return;
            }
            String result = eventHandler.addParticipant(selected.getId(), student.id);
            showResultAlert(result);
            refresh.run();
        });

        Button cancelBtn = createDangerButton("取消報名");
        cancelBtn.setOnAction(e -> {
            Event selected = allEventsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "未選取活動", "請先在表格中點選一個活動。");
                return;
            }
            String result = eventHandler.removeParticipant(selected.getId(), student.id);
            showResultAlert(result);
            refresh.run();
        });

        Button refreshBtn1 = createSecondaryButton("重新整理");
        refreshBtn1.setOnAction(e -> refresh.run());

        HBox allActions = new HBox(10, registerBtn, cancelBtn, refreshBtn1);
        allActions.setAlignment(Pos.CENTER_LEFT);

        VBox allTabContent = new VBox(12, allActions, allEventsTable);
        allTabContent.setPadding(new Insets(16));
        VBox.setVgrow(allEventsTable, Priority.ALWAYS);

        Tab allTab = new Tab("所有活動", allTabContent);
        allTab.setClosable(false);

        // 分頁 2：已註冊活動
        Button cancelMyBtn = createDangerButton("取消選取的活動報名");
        cancelMyBtn.setOnAction(e -> {
            Event selected = registeredTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "未選取活動", "請先在表格中點選要取消的活動。");
                return;
            }
            String result = eventHandler.removeParticipant(selected.getId(), student.id);
            showResultAlert(result);
            refresh.run();
        });

        Button refreshBtn2 = createSecondaryButton("重新整理");
        refreshBtn2.setOnAction(e -> refresh.run());

        HBox myActions = new HBox(10, cancelMyBtn, refreshBtn2);
        myActions.setAlignment(Pos.CENTER_LEFT);

        VBox myTabContent = new VBox(12, myActions, registeredTable);
        myTabContent.setPadding(new Insets(16));
        VBox.setVgrow(registeredTable, Priority.ALWAYS);

        Tab myTab = new Tab("已註冊活動", myTabContent);
        myTab.setClosable(false);

        TabPane tabPane = new TabPane(allTab, myTab);
        tabPane.setPadding(new Insets(8, 12, 12, 12));
        return tabPane;
    }

    // ==================== 主辦者介面 ====================
    private TabPane buildOrganizerView(Organizer organizer) {
        TableView<Event> myEventsTable = createEventTable(null);
        TableView<Event> allEventsTable = createEventTable(null);

        Runnable refresh = () -> {
            myEventsTable.setItems(FXCollections.observableArrayList(eventHandler.getOrganizerEvents(organizer.id)));
            allEventsTable.setItems(FXCollections.observableArrayList(eventHandler.getAllEvents()));
        };
        refresh.run();

        // 雙擊自己建立的活動列可直接編輯
        myEventsTable.setRowFactory(tv -> {
            TableRow<Event> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    showEditEventDialog(row.getItem(), refresh);
                }
            });
            return row;
        });

        // 分頁 1：我建立的活動
        Button createBtn = createPrimaryButton("＋ 建立新活動");
        createBtn.setOnAction(e -> showCreateEventDialog(organizer, refresh));

        Button editBtn = createSecondaryButton("編輯選取的活動");
        editBtn.setOnAction(e -> {
            Event selected = myEventsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "未選取活動", "請先在表格中點選要編輯的活動。");
                return;
            }
            showEditEventDialog(selected, refresh);
        });

        //刪除建立的活動
        Button deleteBtn = createDangerButton("刪除選取的活動");
        deleteBtn.setOnAction(e -> {
            Event selected = myEventsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "未選取活動", "請先在表格中點選要刪除的活動。");
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "確定要刪除活動「" + selected.getTitle() + "」（" + selected.getId() + "）嗎？",
                    ButtonType.OK, ButtonType.CANCEL);
            confirm.setTitle("確認刪除");
            confirm.setHeaderText(null);
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                String result = eventHandler.deleteEvent(selected.getId(), organizer.id);
                showResultAlert(result);
                refresh.run();
            }
        });

        Button refreshBtn1 = createSecondaryButton("重新整理");
        refreshBtn1.setOnAction(e -> refresh.run());

        Label tipLabel = new Label("提示：雙擊活動列可快速編輯");
        tipLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        HBox myActions = new HBox(10, createBtn, editBtn, deleteBtn, refreshBtn1, tipLabel);
        myActions.setAlignment(Pos.CENTER_LEFT);

        VBox myTabContent = new VBox(12, myActions, myEventsTable);
        myTabContent.setPadding(new Insets(16));
        VBox.setVgrow(myEventsTable, Priority.ALWAYS);

        Tab myTab = new Tab("我建立的活動", myTabContent);
        myTab.setClosable(false);

        // 分頁 2：所有活動
        Button refreshBtn2 = createSecondaryButton("重新整理");
        refreshBtn2.setOnAction(e -> refresh.run());

        HBox allActions = new HBox(10, refreshBtn2);
        allActions.setAlignment(Pos.CENTER_LEFT);

        VBox allTabContent = new VBox(12, allActions, allEventsTable);
        allTabContent.setPadding(new Insets(16));
        VBox.setVgrow(allEventsTable, Priority.ALWAYS);

        Tab allTab = new Tab("所有活動", allTabContent);
        allTab.setClosable(false);

        TabPane tabPane = new TabPane(myTab, allTab);
        tabPane.setPadding(new Insets(8, 12, 12, 12));
        return tabPane;
    }

    // ==================== 共用活動表格 ====================
    private TableView<Event> createEventTable(String studentIdForStatus) {
        TableView<Event> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("目前沒有任何活動資料"));

        TableColumn<Event, String> idCol = new TableColumn<>("活動 ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setMinWidth(75);
        idCol.setMaxWidth(100);

        TableColumn<Event, String> titleCol = new TableColumn<>("標題");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setMinWidth(140);

        TableColumn<Event, String> locationCol = new TableColumn<>("地點");
        locationCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLocation()));
        locationCol.setMinWidth(110);

        TableColumn<Event, String> timeCol = new TableColumn<>("時間");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTime()));
        timeCol.setMinWidth(120);

        TableColumn<Event, String> capCol = new TableColumn<>("人數");
        capCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCapacityDisplay()));
        capCol.setMinWidth(75);
        capCol.setMaxWidth(95);

        TableColumn<Event, String> orgCol = new TableColumn<>("主辦者");
        orgCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrganizerId()));
        orgCol.setMinWidth(75);
        orgCol.setMaxWidth(95);

        TableColumn<Event, String> partCol = new TableColumn<>("參加者");
        partCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipantsDisplay()));
        partCol.setMinWidth(130);

        table.getColumns().addAll(idCol, titleCol, locationCol, timeCol, capCol, orgCol, partCol);

        // 學生視角額外顯示報名狀態欄
        if (studentIdForStatus != null) {
            TableColumn<Event, String> statusCol = new TableColumn<>("狀態");
            statusCol.setCellValueFactory(c -> {
                Event ev = c.getValue();
                if (ev.hasParticipant(studentIdForStatus)) {
                    return new SimpleStringProperty("已報名");
                } else if (ev.isFull()) {
                    return new SimpleStringProperty("已額滿");
                } else {
                    return new SimpleStringProperty("可報名");
                }
            });
            statusCol.setMinWidth(75);
            statusCol.setMaxWidth(90);
            table.getColumns().add(statusCol);
        }

        return table;
    }

    // ==================== 建立活動彈窗 ====================
    private void showCreateEventDialog(Organizer organizer, Runnable onSuccess) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("建立新活動");
        dialog.setHeaderText("請填寫活動資訊（欄位內容請勿包含逗號）");

        ButtonType confirmType = new ButtonType("建立", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmType, ButtonType.CANCEL);

        GridPane grid = createFormGrid();
        TextField idField = new TextField();
        idField.setPromptText("例如：E01");
        TextField titleField = new TextField();
        titleField.setPromptText("例如：JavaFX 工作坊");
        TextField locationField = new TextField();
        locationField.setPromptText("例如：工程館 201");
        TextField timeField = new TextField();
        timeField.setPromptText("例如：2026-05-20 14:00");
        TextField capacityField = new TextField();
        capacityField.setPromptText("請輸入正整數，例如：30");

        grid.addRow(0, new Label("活動 ID："), idField);
        grid.addRow(1, new Label("活動標題："), titleField);
        grid.addRow(2, new Label("活動地點："), locationField);
        grid.addRow(3, new Label("活動時間："), timeField);
        grid.addRow(4, new Label("人數上限："), capacityField);

        dialog.getDialogPane().setContent(grid);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(confirmType);
        okBtn.addEventFilter(ActionEvent.ACTION, event -> {
            int capacity;
            try {
                capacity = Integer.parseInt(capacityField.getText().trim());
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "格式錯誤", "人數上限必須是正整數。");
                event.consume();
                return;
            }
            String result = eventHandler.addEvent(
                    idField.getText().trim(),
                    titleField.getText().trim(),
                    locationField.getText().trim(),
                    timeField.getText().trim(),
                    capacity,
                    organizer.id
            );
            showResultAlert(result);
            if (result.startsWith("成功")) {
                onSuccess.run();
            } else {
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    // ==================== 編輯活動彈窗 ====================
    private void showEditEventDialog(Event target, Runnable onSuccess) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("編輯活動");
        dialog.setHeaderText("編輯活動 ID：" + target.getId());

        ButtonType saveType = new ButtonType("儲存變更", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = createFormGrid();
        TextField idField = new TextField(target.getId());
        idField.setDisable(true);
        TextField titleField = new TextField(target.getTitle());
        TextField locationField = new TextField(target.getLocation());
        TextField timeField = new TextField(target.getTime());
        TextField capacityField = new TextField(String.valueOf(target.getCapacity()));

        grid.addRow(0, new Label("活動 ID："), idField);
        grid.addRow(1, new Label("活動標題："), titleField);
        grid.addRow(2, new Label("活動地點："), locationField);
        grid.addRow(3, new Label("活動時間："), timeField);
        grid.addRow(4, new Label("人數上限："), capacityField);

        dialog.getDialogPane().setContent(grid);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveBtn.addEventFilter(ActionEvent.ACTION, event -> {
            int newCapacity;
            try {
                newCapacity = Integer.parseInt(capacityField.getText().trim());
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "格式錯誤", "人數上限必須是正整數。");
                event.consume();
                return;
            }
            String result = eventHandler.editEvent(
                    target.getId(),
                    titleField.getText().trim(),
                    locationField.getText().trim(),
                    timeField.getText().trim(),
                    newCapacity
            );
            showResultAlert(result);
            if (result.startsWith("成功")) {
                onSuccess.run();
            } else {
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    // ==================== 樣式與輔助方法 ====================
    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 24, 12, 16));
        ColumnConstraints c1 = new ColumnConstraints(80);
        ColumnConstraints c2 = new ColumnConstraints(260);
        grid.getColumnConstraints().addAll(c1, c2);
        return grid;
    }

    private Button createPrimaryButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 7 16 7 16;" +
                "-fx-cursor: hand;"
        );
        return btn;
    }

    private Button createDangerButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: #EF4444;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 7 16 7 16;" +
                "-fx-cursor: hand;"
        );
        return btn;
    }

    private Button createSecondaryButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: #334155;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 6 14 6 14;" +
                "-fx-cursor: hand;"
        );
        return btn;
    }

    private void showResultAlert(String message) {
        if (message.startsWith("成功")) {
            showAlert(Alert.AlertType.INFORMATION, "操作成功", message);
        } else {
            showAlert(Alert.AlertType.WARNING, "操作失敗", message);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
