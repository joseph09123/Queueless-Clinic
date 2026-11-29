package ClinicQ;
import java.util.Scanner;

public class ConsultationService {

    String serviceName;

    public void selectService(Scanner input) {

        System.out.println("\n===== CONSULTATION SERVICES =====");
        System.out.println("[1] General Checkup");
        System.out.println("[2] Dental Consultation");
        System.out.println("[3] Maternal/Prenatal Consultation");
        System.out.println("[4] Pediatric Consultation");
        System.out.println("[5] Immunization");
        System.out.print("Select service: ");

        int choice = input.nextInt();

        String[] services = {
            "General Checkup",
            "Dental Consultation",
            "Maternal/Prenatal Consultation",
            "Pediatric Consultation",
            "Immunization"
        };

        if (choice >= 1 && choice <= 5) {
            serviceName = services[choice - 1];
        } else {
            serviceName = "Unspecified";
        }
    }
}