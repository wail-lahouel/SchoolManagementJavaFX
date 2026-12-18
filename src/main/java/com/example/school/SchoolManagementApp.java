package com.example.school;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;

/**
 * TP5 - Part 2: School Management System using JavaFX.
 * Login + Students + Teachers + Grades with TableView and CRUD operations.
 * Data is stored in memory; it is reset when the application is closed.
 */
public class SchoolManagementApp extends Application {
    private Stage primaryStage;

    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<Teacher> teachers = FXCollections.observableArrayList();
    private final ObservableList<Grade> grades = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("School Management System");
        showLogin();
        primaryStage.show();
    }

    // -------------------- 1. LOGIN --------------------
    private void showLogin() {
        Label title = new Label("SCHOOL MANAGEMENT SYSTEM");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #24364b;");

        Label subtitle = new Label("Please sign in to continue");
        subtitle.setStyle("-fx-text-fill: #667085; -fx-font-size: 13px;");

        TextField username = new TextField();
        username.setPromptText("Username");
        username.setMaxWidth(280);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setMaxWidth(280);

        Label message = new Label("Demo account: admin / admin");
        message.setStyle("-fx-text-fill: #667085;");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        stylePrimaryButton(loginButton);
        loginButton.setMaxWidth(280);
        loginButton.setOnAction(event -> {
            if (username.getText().trim().equals("admin")
                    && password.getText().equals("admin")) {
                showDashboard();
            } else {
                message.setText("Incorrect username or password.");
                message.setStyle("-fx-text-fill: #c0392b;");
            }
        });

        VBox card = new VBox(13, title, subtitle, username, password, loginButton, message);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(35));
        card.setMaxWidth(430);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 14;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 18, 0, 0, 5);");

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #edf2f7;");
        primaryStage.setScene(new Scene(root, 900, 600));
    }

    // -------------------- MAIN DASHBOARD --------------------
    private void showDashboard() {
        Label heading = new Label("School Management Dashboard");
        heading.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(event -> showLogin());
        logoutButton.setStyle("-fx-background-color: white; -fx-text-fill: #24364b; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(12, heading, spacer, logoutButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(16, 20, 16, 20));
        topBar.setStyle("-fx-background-color: #24364b;");

        TabPane tabs = new TabPane();
        tabs.getTabs().add(createStudentsTab());
        tabs.getTabs().add(createTeachersTab());
        tabs.getTabs().add(createGradesTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabs);
        root.setStyle("-fx-background-color: #f4f6f9;");
        primaryStage.setScene(new Scene(root, 1050, 700));
    }

    // -------------------- 2. STUDENT REGISTRATION + CRUD --------------------
    private Tab createStudentsTab() {
        TableView<Student> table = new TableView<>(students);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().add(textColumn("Student ID", "id"));
        table.getColumns().add(textColumn("Full name", "name"));
        table.getColumns().add(new TableColumn<Student, Number>("Age") {{
            setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getAge()));
        }});
        table.getColumns().add(textColumn("Class", "className"));
        table.getColumns().add(textColumn("Email", "email"));

        TextField id = new TextField(); id.setPromptText("Student ID");
        TextField name = new TextField(); name.setPromptText("Full name");
        TextField age = new TextField(); age.setPromptText("Age");
        TextField className = new TextField(); className.setPromptText("Class");
        TextField email = new TextField(); email.setPromptText("Email");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                id.setText(selected.getId()); name.setText(selected.getName());
                age.setText(String.valueOf(selected.getAge())); className.setText(selected.getClassName());
                email.setText(selected.getEmail());
            }
        });

        Button add = new Button("Add student");
        Button update = new Button("Update selected");
        Button delete = new Button("Delete selected");
        Button clear = new Button("Clear fields");
        styleButtons(add, update, delete, clear);

        add.setOnAction(e -> {
            try {
                String studentId = required(id, "Student ID");
                String studentName = required(name, "Full name");
                int studentAge = Integer.parseInt(required(age, "Age"));
                if (studentAge <= 0) throw new IllegalArgumentException("Age must be positive.");
                if (containsStudentId(studentId)) throw new IllegalArgumentException("This student ID already exists.");
                students.add(new Student(studentId, studentName, studentAge,
                        required(className, "Class"), required(email, "Email")));
                table.refresh(); clearFields(id, name, age, className, email);
            } catch (Exception ex) { showError(ex.getMessage()); }
        });

        update.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Select a student in the table first."); return; }
            try {
                String newId = required(id, "Student ID");
                if (!newId.equals(selected.getId()) && containsStudentId(newId))
                    throw new IllegalArgumentException("This student ID already exists.");
                selected.setId(newId);
                selected.setName(required(name, "Full name"));
                int studentAge = Integer.parseInt(required(age, "Age"));
                if (studentAge <= 0) throw new IllegalArgumentException("Age must be positive.");
                selected.setAge(studentAge);
                selected.setClassName(required(className, "Class"));
                selected.setEmail(required(email, "Email"));
                table.refresh();
            } catch (Exception ex) { showError(ex.getMessage()); }
        });

        delete.setOnAction(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Select a student to delete."); return; }
            students.remove(selected);
            grades.removeIf(grade -> grade.getStudentName().equals(selected.getName()));
            clearFields(id, name, age, className, email);
        });
        clear.setOnAction(e -> { table.getSelectionModel().clearSelection(); clearFields(id, name, age, className, email); });

        GridPane form = formGrid();
        addFormField(form, 0, "Student ID", id);
        addFormField(form, 1, "Full name", name);
        addFormField(form, 2, "Age", age);
        addFormField(form, 3, "Class", className);
        addFormField(form, 4, "Email", email);
        HBox actions = new HBox(9, add, update, delete, clear);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(13, sectionTitle("Student Registration"), form, actions, sectionTitle("Students list"), table);
        content.setPadding(new Insets(18));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Students", content);
    }

    // -------------------- 3. TEACHER MANAGEMENT + CRUD --------------------
    private Tab createTeachersTab() {
        TableView<Teacher> table = new TableView<>(teachers);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().add(textColumn("Teacher ID", "id"));
        table.getColumns().add(textColumn("Full name", "name"));
        table.getColumns().add(textColumn("Subject", "subject"));
        table.getColumns().add(textColumn("Phone", "phone"));

        TextField id = new TextField(); id.setPromptText("Teacher ID");
        TextField name = new TextField(); name.setPromptText("Full name");
        TextField subject = new TextField(); subject.setPromptText("Subject");
        TextField phone = new TextField(); phone.setPromptText("Phone number");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                id.setText(selected.getId()); name.setText(selected.getName());
                subject.setText(selected.getSubject()); phone.setText(selected.getPhone());
            }
        });

        Button add = new Button("Add teacher");
        Button update = new Button("Update selected");
        Button delete = new Button("Delete selected");
        Button clear = new Button("Clear fields");
        styleButtons(add, update, delete, clear);

        add.setOnAction(e -> {
            try {
                String teacherId = required(id, "Teacher ID");
                if (containsTeacherId(teacherId)) throw new IllegalArgumentException("This teacher ID already exists.");
                teachers.add(new Teacher(teacherId, required(name, "Full name"),
                        required(subject, "Subject"), required(phone, "Phone number")));
                table.refresh(); clearFields(id, name, subject, phone);
            } catch (Exception ex) { showError(ex.getMessage()); }
        });
        update.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Select a teacher in the table first."); return; }
            try {
                String newId = required(id, "Teacher ID");
                if (!newId.equals(selected.getId()) && containsTeacherId(newId))
                    throw new IllegalArgumentException("This teacher ID already exists.");
                selected.setId(newId);
                selected.setName(required(name, "Full name"));
                selected.setSubject(required(subject, "Subject"));
                selected.setPhone(required(phone, "Phone number"));
                table.refresh();
            } catch (Exception ex) { showError(ex.getMessage()); }
        });
        delete.setOnAction(e -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Select a teacher to delete."); return; }
            teachers.remove(selected);
            clearFields(id, name, subject, phone);
        });
        clear.setOnAction(e -> { table.getSelectionModel().clearSelection(); clearFields(id, name, subject, phone); });

        GridPane form = formGrid();
        addFormField(form, 0, "Teacher ID", id);
        addFormField(form, 1, "Full name", name);
        addFormField(form, 2, "Subject", subject);
        addFormField(form, 3, "Phone", phone);
        HBox actions = new HBox(9, add, update, delete, clear);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(13, sectionTitle("Teacher Management"), form, actions, sectionTitle("Teachers list"), table);
        content.setPadding(new Insets(18));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Teachers", content);
    }

    // -------------------- 4. GRADE MANAGEMENT + CRUD --------------------
    private Tab createGradesTab() {
        TableView<Grade> table = new TableView<>(grades);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().add(textColumn("Grade ID", "id"));
        table.getColumns().add(textColumn("Student", "studentName"));
        table.getColumns().add(textColumn("Subject", "subject"));
        TableColumn<Grade, Number> scoreColumn = new TableColumn<>("Score / 20");
        scoreColumn.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getScore()));
        table.getColumns().add(scoreColumn);

        TextField id = new TextField(); id.setPromptText("Grade ID");
        TextField studentName = new TextField(); studentName.setPromptText("Student full name");
        TextField subject = new TextField(); subject.setPromptText("Subject");
        TextField score = new TextField(); score.setPromptText("Score from 0 to 20");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                id.setText(selected.getId()); studentName.setText(selected.getStudentName());
                subject.setText(selected.getSubject()); score.setText(String.valueOf(selected.getScore()));
            }
        });

        Button add = new Button("Add grade");
        Button update = new Button("Update selected");
        Button delete = new Button("Delete selected");
        Button clear = new Button("Clear fields");
        styleButtons(add, update, delete, clear);

        add.setOnAction(e -> {
            try {
                String gradeId = required(id, "Grade ID");
                if (containsGradeId(gradeId)) throw new IllegalArgumentException("This grade ID already exists.");
                double mark = parseScore(score);
                grades.add(new Grade(gradeId, required(studentName, "Student name"),
                        required(subject, "Subject"), mark));
                table.refresh(); clearFields(id, studentName, subject, score);
            } catch (Exception ex) { showError(ex.getMessage()); }
        });
        update.setOnAction(e -> {
            Grade selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Select a grade in the table first."); return; }
            try {
                String newId = required(id, "Grade ID");
                if (!newId.equals(selected.getId()) && containsGradeId(newId))
                    throw new IllegalArgumentException("This grade ID already exists.");
                selected.setId(newId);
                selected.setStudentName(required(studentName, "Student name"));
                selected.setSubject(required(subject, "Subject"));
                selected.setScore(parseScore(score));
                table.refresh();
            } catch (Exception ex) { showError(ex.getMessage()); }
        });
        delete.setOnAction(e -> {
            Grade selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Select a grade to delete."); return; }
            grades.remove(selected);
            clearFields(id, studentName, subject, score);
        });
        clear.setOnAction(e -> { table.getSelectionModel().clearSelection(); clearFields(id, studentName, subject, score); });

        GridPane form = formGrid();
        addFormField(form, 0, "Grade ID", id);
        addFormField(form, 1, "Student name", studentName);
        addFormField(form, 2, "Subject", subject);
        addFormField(form, 3, "Score / 20", score);
        HBox actions = new HBox(9, add, update, delete, clear);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(13, sectionTitle("Grade Management"), form, actions, sectionTitle("Grades list"), table);
        content.setPadding(new Insets(18));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Grades", content);
    }

    // -------------------- REUSABLE HELPERS --------------------
    private <T> TableColumn<T, String> textColumn(String title, String property) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(property));
        return column;
    }

    private GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(9);
        grid.setPadding(new Insets(12));
        grid.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
        return grid;
    }

    private void addFormField(GridPane grid, int row, String labelText, Control input) {
        Label label = new Label(labelText + ":");
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #344054;");
        input.setPrefWidth(190);
        grid.add(label, 0, row);
        grid.add(input, 1, row);
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #24364b;");
        return label;
    }

    private void stylePrimaryButton(Button button) {
        button.setStyle("-fx-background-color: #3178c6; -fx-text-fill: white;"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 9 18 9 18;");
    }

    private void styleButtons(Button... buttons) {
        for (Button button : buttons) stylePrimaryButton(button);
    }

    private String required(TextField field, String label) {
        String value = field.getText() == null ? "" : field.getText().trim();
        if (value.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return value;
    }

    private double parseScore(TextField field) {
        double value = Double.parseDouble(required(field, "Score"));
        if (value < 0 || value > 20) throw new IllegalArgumentException("Score must be between 0 and 20.");
        return value;
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) field.clear();
    }

    private boolean containsStudentId(String id) {
        return students.stream().anyMatch(student -> student.getId().equalsIgnoreCase(id));
    }
    private boolean containsTeacherId(String id) {
        return teachers.stream().anyMatch(teacher -> teacher.getId().equalsIgnoreCase(id));
    }
    private boolean containsGradeId(String id) {
        return grades.stream().anyMatch(grade -> grade.getId().equalsIgnoreCase(id));
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input error");
        alert.setHeaderText("Please check your information");
        alert.setContentText(message == null || message.isBlank() ? "Invalid input." : message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
