
package clinic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.Scanner;

public class ClinicQApp {

        public static void main(String[] args) {

                Scanner input = new Scanner(System.in);

                // Create clinic service
                ClinicService service = new ClinicService();

                // Let the user select a service
                service.selectService(input);

                // Stop if no valid service was selected
                if (service.getServiceName().equals("")) {
                System.out.println("Application stopped due to invalid service selection.");
                input.close();
                return;
                }

                // Create user account
                UserAccount account = new UserAccount(
                        1, "admin", "admin123", "Staff"
                );

                // Create patient
                Patient patient = new Patient(
                        1,
                        "Juan Dela Cruz",
                        "Bulusan",
                        "Poctol",
                        "09123456789",
                        "Regular",
                        true
                );

                // Create clinic staff
                ClinicStaff staff = new ClinicStaff(
                        1,
                        "Maria Santos",
                        "Receptionist"
                );

                // Create appointment
                Appointment appointment = new Appointment(
                        1,
                        LocalDate.now(),
                        "Booked"
                );

                // Create appointment slot
                AppointmentSlot slot = new AppointmentSlot(
                        1,
                        LocalDate.now(),
                        LocalTime.of(8, 0),
                        LocalTime.of(9, 0),
                        10,
                        0
                );

                // Create queue entry
                QueueEntry queue = new QueueEntry(
                        1,
                        1,
                        "Waiting",
                        LocalDateTime.now()
                );

                // Create consultation history
                ConsultationHistory history = new ConsultationHistory();

                // Create clinic policy
                ClinicPolicy policy = new ClinicPolicy(
                        "Patients must belong to the covered barangay.",
                        "Valid patient information must be verified.",
                        "Follow the approved daily slot capacity.",
                        "Medical urgency must be properly assessed."
                );

                // Display clinic information
                System.out.println("\n==================================");
                System.out.println("          QUEUELESS CLINIC");
                System.out.println("==================================");

                System.out.println("Service: " + service.getServiceName());
                System.out.println("Account: " + account.getUsername());
                System.out.println("Patient: " + patient.getFullName());
                System.out.println("Staff: " + staff.getFullName());
                System.out.println("Appointment: " + appointment.getStatus());
                System.out.println("Available Slot: " + slot.checkAvailability());
                System.out.println("Queue Number: " + queue.getQueueNumber());
                System.out.println("Queue Status: " + queue.getQueueStatus());

                // Demonstrate inheritance and polymorphism
                System.out.println("\n===== PERSON INFORMATION =====");

                Person[] people = {patient, staff};

                for (Person person : people) {
                person.displayDetails();
                }

                // Display consultation history
                history.displayHistory();

                // Display clinic policies
                policy.displayPolicy();

                System.out.println("\n==================================");
                System.out.println("Application started successfully.");
                System.out.println("==================================");

                input.close();
                }
}
