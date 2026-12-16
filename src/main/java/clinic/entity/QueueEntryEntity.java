package clinic.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity @Table(name="queue_entries",uniqueConstraints={@UniqueConstraint(name="uk_queue_appointment",columnNames="appointment_id"),@UniqueConstraint(name="uk_queue_daily_number",columnNames={"queue_date","queue_number"})},indexes=@Index(columnList="queue_date,category,status"))
public class QueueEntryEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="appointment_id",nullable=false) private AppointmentEntity appointment;
 @Column(name="queue_date",nullable=false) private LocalDate queueDate;
 @Column(name="queue_number",nullable=false) private int queueNumber;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private QueueCategory category;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private QueueStatus status=QueueStatus.WAITING;
 @Column(name="checked_in_at",nullable=false) private LocalDateTime checkedInAt=LocalDateTime.now();
 protected QueueEntryEntity(){} public QueueEntryEntity(AppointmentEntity appointment,LocalDate date,int number,QueueCategory category){this.appointment=java.util.Objects.requireNonNull(appointment);this.queueDate=date;this.queueNumber=number;this.category=java.util.Objects.requireNonNull(category);}
 public Long getId(){return id;} public AppointmentEntity getAppointment(){return appointment;} public LocalDate getQueueDate(){return queueDate;} public int getQueueNumber(){return queueNumber;} public QueueCategory getCategory(){return category;} public QueueStatus getStatus(){return status;} public void setStatus(QueueStatus v){status=java.util.Objects.requireNonNull(v);} public LocalDateTime getCheckedInAt(){return checkedInAt;}
}
