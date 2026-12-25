
import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// Stores the details of a student.
class Student {
    private String name;
    private double grade;

    // Initializes the student's name and grade.
    public Student(String name, double grade) {
        this.name = name;
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGrade(double grade) {
        this.grade = grade;
    }
}

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();

    // Stores student records in this text file.
    private static final String FILE_NAME = "students.txt";

    public static void main(String[] args) {

        // Load previously saved students when the program starts.
        loadStudents();

        int choice;

        do {
            System.out.println("\n===== STUDENT GRADE TRACKER =====");
            System.out.println("1. Add student");
            System.out.println("2. View all students");
            System.out.println("3. Update a student's grade");
            System.out.println("4. Delete a student");
            System.out.println("5. Show summary report");
            System.out.println("6. Exit");

            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    updateGrade();
                    break;

                case 4:
                    deleteStudent();
                    break;

                case 5:
                    showSummaryReport();
                    break;

                case 6:
                    // Save the latest records before exiting.
                    saveStudents();
                    System.out.println("Thank you for using Student Grade Tracker!");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1 to 6.");
            }

        } while (choice != 6);

        sc.close();
    }

    // Takes an integer input and handles invalid entries.
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    // Accepts grades only between 0 and 100.
    private static double readGrade() {
        while (true) {
            System.out.print("Enter grade (0-100): ");

            try {
                double grade = Double.parseDouble(sc.nextLine().trim());

                if (Double.isFinite(grade) && grade >= 0 && grade <= 100) {
                    return grade;
                }

                System.out.println("Grade must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric grade.");
            }
        }
    }

    // Adds a new student to the list.
    private static void addStudent() {
        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        double grade = readGrade();

        students.add(new Student(name, grade));
        saveStudents();

        System.out.println("Student added successfully!");
    }

    // Shows the details of all students.
    private static void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }

        printStudentTable();
    }

    // Updates the grade of an existing student.
    private static void updateGrade() {
        if (students.isEmpty()) {
            System.out.println("No students available to update.");
            return;
        }

        System.out.print("Enter the name of the student to update: ");
        String name = sc.nextLine().trim();

        Student student = findStudent(name);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        double newGrade = readGrade();
        student.setGrade(newGrade);
        saveStudents();

        System.out.println("Grade updated successfully!");
    }

    // Removes a student from the list.
    private static void deleteStudent() {
        if (students.isEmpty()) {
            System.out.println("No students available to delete.");
            return;
        }

        System.out.print("Enter the name of the student to delete: ");
        String name = sc.nextLine().trim();

        Student student = findStudent(name);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        students.remove(student);
        saveStudents();

        System.out.println("Student deleted successfully!");
    }

    // Searches for a student by name.
    private static Student findStudent(String name) {
        for (Student student : students) {
            if (student.getName().equalsIgnoreCase(name)) {
                return student;
            }
        }

        return null;
    }

    // Displays student names and grades in a table.
    private static void printStudentTable() {
        System.out.println("\n------------------------------------");
        System.out.printf("%-20s %10s%n", "Student Name", "Grade");
        System.out.println("------------------------------------");

        for (Student student : students) {
            System.out.printf(
                "%-20s %10.2f%n",
                student.getName(),
                student.getGrade()
            );
        }

        System.out.println("------------------------------------");
    }

    // Calculates and displays the class summary.
    private static void showSummaryReport() {
        if (students.isEmpty()) {
            System.out.println("No students available for the summary report.");
            System.out.println("Total number of students: 0");
            return;
        }

        printStudentTable();

        double total = 0;
        Student highest = students.get(0);
        Student lowest = students.get(0);

        for (Student student : students) {
            double grade = student.getGrade();

            total += grade;

            if (grade > highest.getGrade()) {
                highest = student;
            }

            if (grade < lowest.getGrade()) {
                lowest = student;
            }
        }

        double average = total / students.size();

        System.out.println("\n========== SUMMARY REPORT ==========");
        System.out.printf("Average score : %.2f%n", average);
        System.out.printf(
            "Highest score : %.2f (%s)%n",
            highest.getGrade(),
            highest.getName()
        );
        System.out.printf(
            "Lowest score  : %.2f (%s)%n",
            lowest.getGrade(),
            lowest.getName()
        );
        System.out.println("Total students: " + students.size());
        System.out.println("====================================");
    }

    // Saves all student records to the text file.
    private static void saveStudents() {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            for (Student student : students) {
                // Separate the name and grade with a comma.
                writer.write(
                    student.getName() + "," + student.getGrade()
                    + System.lineSeparator()
                );
            }
        } catch (IOException e) {
            System.out.println("Error saving student records: " + e.getMessage());
        }
    }

    // Reads saved records when the program starts.
    private static void loadStudents() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] details = line.split(",", 2);

                if (details.length == 2) {
                    try {
                        String name = details[0];
                        double grade = Double.parseDouble(details[1]);

                        if (!name.trim().isEmpty()
                                && Double.isFinite(grade)
                                && grade >= 0 && grade <= 100) {
                            students.add(new Student(name, grade));
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping an invalid record in the file.");
                    }
                }
            }

            System.out.println("Student records loaded: " + students.size());

        } catch (IOException e) {
            System.out.println("Error loading student records: " + e.getMessage());
        }
    }
}
