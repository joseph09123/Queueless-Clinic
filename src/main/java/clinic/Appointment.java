
package clinic;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private int appointmentID;
    private int patientID;
    private LocalDate appointmentDate;
    private String status;
    private String consultationService;
    private int slotID;
    private LocalTime appointmentStartTime;
    private LocalTime appointmentEndTime;

    public Appointment(int appointmentID, LocalDate appointmentDate, String status) {
        this(appointmentID, 0, appointmentDate, status, "General Checkup");
    }

    public Appointment(int appointmentID, int patientID, LocalDate appointmentDate, String status) {
        this(appointmentID, patientID, appointmentDate, status, "General Checkup");
    }

    public Appointment(int appointmentID, int patientID, LocalDate appointmentDate,
                       String status, String consultationService) {

        // Validate appointment ID
        if (appointmentID <= 0) {
            System.out.println("Invalid appointment ID.");
            return;
        }

        // Validate patient reference when supplied
        if (patientID < 0) {
            System.out.println("Invalid patient ID.");
            return;
        }

        // Validate appointment date
        if (appointmentDate == null) {
            System.out.println("Appointment date cannot be empty.");
            return;
        }

        // Validate appointment status
        if (status == null || status.length() == 0) {
            System.out.println("Appointment status cannot be empty.");
            return;
        }

        // Validate accepted appointment status
        if (!(status.equals("Booked") ||
                status.equals("Cancelled") ||
                status.equals("Check-in") ||
                status.equals("In Consultation") ||
                status.equals("Done") ||
                status.equals("No-Show"))) {
            System.out.println("Invalid appointment status.");
            return;
        }

        // Validate consultation service
        if (consultationService == null || consultationService.isBlank()) {
            System.out.println("Consultation service cannot be empty.");
            return;
        }

        // Assign values if the information is valid
        this.appointmentID = appointmentID;
        this.patientID = patientID;
        this.appointmentDate = appointmentDate;
        this.status = status;
        this.consultationService = consultationService;
    }

    public Appointment(int appointmentID, int patientID, LocalDate appointmentDate, String status, String consultationService, int slotID, LocalTime startTime, LocalTime endTime) {
        this(appointmentID, patientID, appointmentDate, status, consultationService);
        this.slotID = slotID;
        this.appointmentStartTime = startTime;
        this.appointmentEndTime = endTime;
    }

    // Getters
    public int getAppointmentID() {
        return appointmentID;
    }

    public int getPatientID() {
        return patientID;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public String getStatus() {
        return status;
    }

    public String getConsultationService() {
        return consultationService;
    }

    public int getSlotID() { return slotID; }
    public LocalTime getAppointmentStartTime() { return appointmentStartTime; }
    public LocalTime getAppointmentEndTime() { return appointmentEndTime; }

    // Book appointment
    public void bookAppointment() {
        status = "Booked";
        System.out.println("Appointment booked successfully.");
    }

    // Cancel appointment
    public void cancelAppointment() {
        status = "Cancelled";
        System.out.println("Appointment cancelled successfully.");
    }

    // Update appointment status
    public void updateStatus(String status) {

        // Validate appointment status before updating
        if (status == null || status.length() == 0) {
            System.out.println("Appointment status cannot be empty.");
            return;
        }

        // Validate accepted appointment status
        if (!(status.equals("Booked") ||
                status.equals("Cancelled") ||
                status.equals("Check-in") ||
                status.equals("In Consultation") ||
                status.equals("Done") ||
                status.equals("No-Show"))) {
            System.out.println("Invalid appointment status.");
            return;
        }

        this.status = status;
        System.out.println("Appointment status updated successfully.");
    }
}
