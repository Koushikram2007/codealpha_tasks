import java.util.ArrayList;
import java.util.Scanner;

public class GradeTracker {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<String> sNames = new ArrayList<>();
        ArrayList<Double> sGrades = new ArrayList<>();

        System.out.println("=== Student Grade Tracker ===");
        System.out.println("Enter student details. Type 'done' when finished.\n");

        while (true) {
            System.out.print("Enter student name : ");
            String name = scanner.nextLine().trim();

            if (name.equalsIgnoreCase("done")) {
                break;
            }

            if (name.isEmpty()) {
                System.out.println("Name cannot be empty. Please try again.");
                continue;
            }

            double grade = -1;
            while (true) {
                System.out.print("Enter grade for " + name + " (0 - 100): ");
                String gradeInput = scanner.nextLine();
                try {
                    grade = Double.parseDouble(gradeInput);
                    if (grade >= 0 && grade <= 100) {
                        break;
                    } else {
                        System.out.println("Invalid grade. Please enter a value between 0 and 100.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a valid number for the grade.");
                }
            }

            sNames.add(name);
            sGrades.add(grade);
            System.out.println("Added: " + name + " - " + grade + "\n");
        }

        if (sNames.isEmpty()) {
            System.out.println("\nNo student data was entered.");
        } else {
            displaySummaryReport(sNames, sGrades);
        }

        scanner.close();
    }

    private static void displaySummaryReport(ArrayList<String> names, ArrayList<Double> grades) {
        double total = 0;
        double high = grades.get(0);
        double low = grades.get(0);
        String highStudent = names.get(0);
        String lowStudent = names.get(0);

        for (int i = 0; i < grades.size(); i++) {
            double currGrade = grades.get(i);
            total += currGrade;

            if (currGrade > high) {
                high = currGrade;
                highStudent = names.get(i);
            }

            if (currGrade < low) {
                low = currGrade;
                lowStudent = names.get(i);
            }
        }

        double average = total / grades.size();

        System.out.println("\n=================================");
        System.out.println("         SUMMARY REPORT          ");
        System.out.println("=================================");
        System.out.printf("%-15s %-10s\n","Student Name", "Grade");
        System.out.println("---------------------------------");
        
        for (int i = 0; i < names.size(); i++) {
            System.out.printf("%-15s %-10.2f\n", names.get(i), grades.get(i));
        }
        
        System.out.println("---------------------------------");
        System.out.printf("Total Students: %d\n", names.size());
        System.out.printf("Average Score:  %.2f\n", average);
        System.out.printf("Highest Score:  %.2f (%s)\n", high, highStudent);
        System.out.printf("Lowest Score:   %.2f (%s)\n", low, lowStudent);
        System.out.println("=================================");
    }
}