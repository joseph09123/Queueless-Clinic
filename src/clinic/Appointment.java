package clinic;

import java.time.LocalDate;

public class Appointment {
    private int appointmentID;
    private LocalDate appointmentDate;
    private String status;

    public Appointment(int appointmentID, LocalDate appointmentDate, String status) {

        // Validate appointment ID
        if (appointmentID <= 0) {
            System.out.println("Invalid appointment ID.");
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

        // Assign values if the information is valid
        this.appointmentID = appointmentID;
        this.appointmentDate = appointmentDate;
        this.status = status;
    }

    public int getAppointmentID() {
        return appointmentID;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void bookAppointment() {
        status = "Booked";
    }

    public void cancelAppointment() {
        status = "Cancelled";
    }

    public void updateStatus(String status) {

        // Validate appointment status before updating
        if (status == null || status.length() == 0) {
            System.out.println("Appointment status cannot be empty.");
            return;
        }

        this.status = status;
    }
}
