package ClinicQ;
import java.util.Scanner;

public class ClinicSystem {

    public void runPatientWorkflow(Scanner input) {

        Patient patient = new Patient();
        ConsultationService service = new ConsultationService();
        Appointment appointment = new Appointment();

        patient.registerPatient(input);
        service.selectService(input);
        appointment.bookAppointment(input, patient, service);
    }

    public void runStaffWorkflow(Scanner input) {

        ClinicStaff staff = new ClinicStaff();

        staff.manageClinic(input);
    }
}