package ClinicQ;
public class QueueEntry {

    String patientName;
    String consultation;
    String status;

    public QueueEntry(
        String patientName,
        String consultation,
        String status
    ) {
        this.patientName = patientName;
        this.consultation = consultation;
        this.status = status;
    }

    public void displayEntry() {

        System.out.println("\n===== QUEUE ENTRY =====");
        System.out.println("Patient: " + patientName);
        System.out.println("Consultation: " + consultation);
        System.out.println("Status: " + status);
    }
}