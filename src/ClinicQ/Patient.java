package ClinicQ;
import java.util.Scanner;

public class Patient {

    String name;
    String barangay;
    String classification;

    public void registerPatient(Scanner input) {

        input.nextLine();

        System.out.println("\n===== PATIENT REGISTRATION =====");

        System.out.print("Patient Name: ");
        name = input.nextLine();

        System.out.print("Barangay: ");
        barangay = input.nextLine();

        System.out.println("\nPatient Classification:");
        System.out.println("[1] Regular");
        System.out.println("[2] Senior");
        System.out.println("[3] PWD");
        System.out.println("[4] Pregnant");
        System.out.println("[5] Child");
        System.out.println("[6] Infant");
        System.out.print("Enter classification: ");

        int choice = input.nextInt();

        String[] classifications = {
            "Regular", "Senior", "PWD",
            "Pregnant", "Child", "Infant"
        };

        if (choice >= 1 && choice <= 6) {
            classification = classifications[choice - 1];
        } else {
            classification = "Unspecified";
        }
    }
}