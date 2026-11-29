package clinic;

import java.time.LocalDate;

public class Appointment {
    private int appointmentID;
    private LocalDate appointmentDate;
    private String status;

    public Appointment(int appointmentID, LocalDate appointmentDate, String status) {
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
        this.status = status;
    }
}