package clinic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ClinicQApp {

    public static void main(String[] args) {

        // Create a clinic service
        ClinicService service = new ClinicService(
                1, "General Consultation", "General clinic consultation"
        );

        // Create a user account
        UserAccount account = new UserAccount(
                1, "admin", "admin123", "Staff"
        );

        // Create an appointment slot
        AppointmentSlot slot = new AppointmentSlot(
                1,
                LocalDate.now(),
                LocalTime.of(8, 0),
                LocalTime.of(8, 30),
                5
        );

        // Create a patient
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
                1, "Maria Santos", "Receptionist"
        );

        // Create an appointment
        Appointment appointment = new Appointment(
                1, LocalDate.now(), "Booked"
        );

        // Create consultation history
        ConsultationHistory history = new ConsultationHistory(
                1, LocalDate.now(), "General Consultation", "Completed"
        );

        // Create a queue entry
        QueueEntry queue = new QueueEntry(
                1, 1, "Waiting", LocalDateTime.now()
        );

        // Create clinic policy
        ClinicPolicy policy = new ClinicPolicy(
                1,
                "Follow the clinic cancellation policy.",
                "Follow the clinic queue policy.",
                "Follow the approved slot capacity."
        );

        // Display sample information
        System.out.println("==================================");
        System.out.println("          QUEUELESS CLINIC");
        System.out.println("==================================");

        System.out.println("Service: " + service.getServiceName());
        System.out.println("Account: " + account.getUsername());
        System.out.println("Patient: " + patient.getFullName());
        System.out.println("Staff: " + staff.getFullName());
        System.out.println("Appointment: " + appointment.getStatus());
        System.out.println("Available Slot: " + slot.checkAvailability());
        System.out.println("Consultation: " + history.getConsultationType());
        System.out.println("Queue Number: " + queue.getQueueNumber());
        System.out.println("Queue Status: " + queue.getQueueStatus());
        System.out.println("Policy ID: " + policy.getPolicyID());

        System.out.println("==================================");
        System.out.println("Application started successfully.");
    }
}