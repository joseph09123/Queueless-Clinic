package clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="consultations")
public class ConsultationEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="appointment_id",nullable=false,unique=true) private AppointmentEntity appointment;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="doctor_id",nullable=false) private DoctorEntity doctor;
    @Column(name="outcome_summary",length=1200) private String outcomeSummary;
    @Column(name="started_at") private LocalDateTime startedAt;
    @Column(name="completed_at") private LocalDateTime completedAt;
    protected ConsultationEntity() {}
    public ConsultationEntity(AppointmentEntity appointment,DoctorEntity doctor){this.appointment=appointment;this.doctor=doctor;this.startedAt=LocalDateTime.now();}
    public Long getId(){return id;} public AppointmentEntity getAppointment(){return appointment;} public DoctorEntity getDoctor(){return doctor;} public String getOutcomeSummary(){return outcomeSummary;} public void complete(String summary){if(summary==null||summary.isBlank())throw new IllegalArgumentException("A brief consultation outcome is required.");if(completedAt!=null)throw new IllegalStateException("Consultation is already completed.");outcomeSummary=summary.trim();completedAt=LocalDateTime.now();} public LocalDateTime getStartedAt(){return startedAt;} public LocalDateTime getCompletedAt(){return completedAt;}
}
