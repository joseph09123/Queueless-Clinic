
package clinic;

import java.util.Scanner;

public class ClinicService {

    private String serviceName;

    // Constructor
    public ClinicService() {
        serviceName = "";
    }

    // Getter
    public String getServiceName() {
        return serviceName;
    }

    // Select consultation service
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

        // Check if the input is a number
        if (!input.hasNextInt()) {
            System.out.println("Please enter a number.");

            // Clear invalid input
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

        // Validate service selection
        if (choice >= 1 && choice <= 5) {
            serviceName = services[choice - 1];
            System.out.println("Selected service: " + serviceName);
        } else {
            serviceName = "";
            System.out.println("Invalid service selection.");
        }
    }
}
