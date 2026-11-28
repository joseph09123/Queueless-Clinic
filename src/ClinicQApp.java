package ClinicQ;
import java.util.Scanner;

public class ClinicQApp {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        ClinicSystem clinic = new ClinicSystem();

        System.out.println("================================");
        System.out.println("         CLINICQ SYSTEM");
        System.out.println("================================");
        System.out.println("[1] Patient Portal");
        System.out.println("[2] Clinic Staff Portal");
        System.out.println("[0] Exit");
        System.out.println("================================");
        System.out.print("Enter choice: ");

        int choice = input.nextInt();

        if (choice == 1) {
            clinic.runPatientWorkflow(input);
        } 
        else if (choice == 2) {
            clinic.runStaffWorkflow(input);
        } 
        else {
            System.out.println("Thank you for using ClinicQ!");
        }

        input.close();
    }
}