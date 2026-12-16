package clinic;

import java.time.LocalDate;

public interface AppointmentManagement {
    Appointment bookAppointment(int patientId, LocalDate date);
    Appointment bookAppointment(int patientId, LocalDate date, String consultationService);
    Appointment bookAppointment(int patientId, int slotId);
    Appointment cancelPatientAppointment(int patientId, int appointmentId);
}
