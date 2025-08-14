package gardetracker;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.ArrayList;

public class StudentGradesApp extends Application {

    private ArrayList<Student> students = new ArrayList<>();
    private TableView<Student> table = new TableView<>();
    private int studentCounter = 1; // Auto ID

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Input fields
        TextField rollField = new TextField();
        rollField.setPromptText("Roll Number");

        TextField nameField = new TextField();
        nameField.setPromptText("Student Name");

        TextField scoreField = new TextField();
        scoreField.setPromptText("Score");

        // Search field (wider width)
        TextField searchField = new TextField();
        searchField.setPromptText("Enter Roll Number to Search");
        searchField.setPrefWidth(300);
        Button searchBtn = new Button("Search");

        // Buttons
        Button addBtn = new Button("Add Student");
        Button summaryBtn = new Button("Show Summary");
        Button showAllBtn = new Button("Show All");
        Button exitBtn = new Button("Exit");

        // Labels for results
        Label avgLabel = new Label("Average: ");
        Label highLabel = new Label("Highest: ");
        Label lowLabel = new Label("Lowest: ");

        // Table columns with preferred widths                         c                                                                                                                                                                                                                                                                                                            
        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        idCol.setPrefWidth(50);

        TableColumn<Student, String> rollCol = new TableColumn<>("Roll No");
        rollCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRollNumber()));
        rollCol.setPrefWidth(100);

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(200);

        TableColumn<Student, String> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getScore())));
        scoreCol.setPrefWidth(100);

        TableColumn<Student, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGrade()));
        gradeCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, rollCol, nameCol, scoreCol, gradeCol);

        // Add student button logic
        addBtn.setOnAction(e -> {
            try {
                String rollNo = rollField.getText();
                String name = nameField.getText();
                double score = Double.parseDouble(scoreField.getText());

                if (rollNo.isEmpty() || name.isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter Roll Number and Name.");
                    alert.showAndWait();
                    return;
                }

                String grade = calculateGrade(score);

                Student s = new Student(studentCounter++, rollNo, name, score, grade);
                students.add(s);
                table.getItems().add(s);

                rollField.clear();
                nameField.clear();
                scoreField.clear();
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Please enter a valid score.");
                alert.showAndWait();
            }
        });

        // Search button logic
        searchBtn.setOnAction(e -> {
            String rollNo = searchField.getText().trim();
            if (rollNo.isEmpty()) return;

            table.getItems().clear();
            for (Student s : students) {
                if (s.getRollNumber().equalsIgnoreCase(rollNo)) {
                    table.getItems().add(s);
                    break;
                }
            }
        });

        // Show all button logic
        showAllBtn.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(students);
        });

        // Summary button logic
        summaryBtn.setOnAction(e -> {
            if (students.isEmpty()) return;
            double sum = 0, highest = Double.MIN_VALUE, lowest = Double.MAX_VALUE;
            for (Student s : students) {
                sum += s.getScore();
                if (s.getScore() > highest) highest = s.getScore();
                if (s.getScore() < lowest) lowest = s.getScore();
            }
            avgLabel.setText("Average: " + String.format("%.2f", sum / students.size()));
            highLabel.setText("Highest: " + highest);
            lowLabel.setText("Lowest: " + lowest);
        });

        // Exit button logic
        exitBtn.setOnAction(e -> primaryStage.close());

        // Layout
        VBox layout = new VBox(10,
                new HBox(10, rollField, nameField, scoreField, addBtn, summaryBtn),
                new HBox(10, searchField, searchBtn, showAllBtn),
                table,
                new HBox(20, avgLabel, highLabel, lowLabel),
                new HBox(exitBtn) {{ setAlignment(Pos.CENTER); }}
        );
        layout.setStyle("-fx-padding: 10;");

        Scene scene = new Scene(layout, 750, 500);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Student Grades Manager");
        primaryStage.show();
    }

    // Grade calculation
    private String calculateGrade(double score) {
        if (score >= 90) return "A";
        else if (score >= 80) return "B";
        else if (score >= 70) return "C";
        else if (score >= 60) return "D";
        else return "F";
    }
}

// Student class
class Student {
    private int id;
    private String rollNumber;
    private String name;
    private double score;
    private String grade;

    public Student(int id, String rollNumber, String name, double score, String grade) {
        this.id = id;
        this.rollNumber = rollNumber;
        this.name = name;
        this.score = score;
        this.grade = grade;
    }

    public int getId() { return id; }
    public String getRollNumber() { return rollNumber; }
    public String getName() { return name; }
    public double getScore() { return score; }
    public String getGrade() { return grade; }
}
