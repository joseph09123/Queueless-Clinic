package ClinicQ;
import java.util.Scanner;

public class Appointment {

    public void bookAppointment(
        Scanner input,
        Patient patient,
        ConsultationService service
    ) {

        AppointmentSlot slot = new AppointmentSlot();

        String appointmentTime = slot.selectSlot(input);

        if (appointmentTime == null) {
            System.out.println("Invalid appointment slot.");
            return;
        }

        System.out.println("\n===== APPOINTMENT SUMMARY =====");
        System.out.println("Patient: " + patient.name);
        System.out.println("Barangay: " + patient.barangay);
        System.out.println("Classification: " + patient.classification);
        System.out.println("Consultation: " + service.serviceName);
        System.out.println("Appointment Time: " + appointmentTime);

        System.out.println("\nAppointment request submitted.");
        System.out.println("Status: Pending Verification");

        QueueEntry entry = new QueueEntry(
            patient.name,
            service.serviceName,
            "Pending Verification"
        );

        entry.displayEntry();
    }
}