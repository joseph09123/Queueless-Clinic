package clinic;

import java.time.LocalDate;

public class ConsultationHistory {
    private int historyID;
    private LocalDate consultationDate;
    private String consultationType;
    private String appointmentStatus;

    public ConsultationHistory(int historyID, LocalDate consultationDate,
                            String consultationType, String appointmentStatus) {
        this.historyID = historyID;
        this.consultationDate = consultationDate;
        this.consultationType = consultationType;
        this.appointmentStatus = appointmentStatus;
    }

    public int getHistoryID() {
        return historyID;
    }

    public LocalDate getConsultationDate() {
        return consultationDate;
    }

    public String getConsultationType() {
        return consultationType;
    }

    public String getAppointmentStatus() {
        return appointmentStatus;
    }

    public void recordConsultation(String consultationType, String appointmentStatus) {
        this.consultationType = consultationType;
        this.appointmentStatus = appointmentStatus;
        this.consultationDate = LocalDate.now();
    }
}