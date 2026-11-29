
package ClinicQ;

import java.util.Scanner;

public class ConsultationService {

    private String serviceName;

    public ConsultationService() {
        serviceName = "";
    }

    public String getServiceName() {
        return serviceName;
    }

    public void selectService(Scanner input) {

        if (input == null) {
            System.out.println("Invalid input.");
            return;
        }

        System.out.println("\n===== CONSULTATION SERVICES =====");
        System.out.println("[1] General Checkup");
        System.out.println("[2] Dental Consultation");
        System.out.println("[3] Maternal/Prenatal Consultation");
        System.out.println("[4] Pediatric Consultation");
        System.out.println("[5] Immunization");
        System.out.print("Select service: ");

        if (!input.hasNextInt()) {
            System.out.println("Please enter a number.");
            input.nextLine();
            return;
        }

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
            System.out.println("Selected service: " + serviceName);
        } else {
            System.out.println("Invalid service selection.");
        }
    }
}
