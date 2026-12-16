package clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="appointment_status_history", indexes=@Index(columnList="appointment_id,changed_at"))
public class AppointmentStatusHistoryEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="appointment_id",nullable=false) private AppointmentEntity appointment;
    @Column(name="previous_status",length=24) private String previousStatus;
    @Column(name="new_status",nullable=false,length=24) private String newStatus;
    @Column(name="changed_by",length=80) private String changedBy;
    @Column(name="changed_at",nullable=false) private LocalDateTime changedAt=LocalDateTime.now();
    protected AppointmentStatusHistoryEntity() {}
    public AppointmentStatusHistoryEntity(AppointmentEntity appointment,String previousStatus,String newStatus,String changedBy){this.appointment=appointment;this.previousStatus=previousStatus;this.newStatus=newStatus;this.changedBy=changedBy;}
    public Long getId(){return id;} public AppointmentEntity getAppointment(){return appointment;} public String getPreviousStatus(){return previousStatus;} public String getNewStatus(){return newStatus;} public String getChangedBy(){return changedBy;} public LocalDateTime getChangedAt(){return changedAt;}
}
