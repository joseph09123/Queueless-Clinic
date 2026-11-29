package ClinicQ;
import java.util.Scanner;

public class ClinicStaff {

    public void manageClinic(Scanner input) {

        System.out.println("\n===== CLINIC STAFF PORTAL =====");
        System.out.println("[1] Monitor Appointment Queue");
        System.out.println("[2] View Consultation History");
        System.out.println("[3] View Clinic Policies");
        System.out.println("[0] Exit");
        System.out.print("Enter choice: ");

        int choice = input.nextInt();

        if (choice == 1) {
            QueueEntry entry = new QueueEntry(
                "No patient",
                "No consultation",
                "No queue records"
            );
            entry.displayEntry();

        } else if (choice == 2) {
            ConsultationHistory history = new ConsultationHistory();
            history.displayHistory();

        } else if (choice == 3) {
            ClinicPolicy policy = new ClinicPolicy();
            policy.displayPolicy();

        } else {
            System.out.println("Exiting Staff Portal...");
        }
    }
}