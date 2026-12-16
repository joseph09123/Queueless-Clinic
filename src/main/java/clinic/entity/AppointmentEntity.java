package clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="appointments",indexes={@Index(columnList="patient_id,status"),@Index(columnList="slot_id,status")})
public class AppointmentEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="patient_id",nullable=false) private PatientEntity patient;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="slot_id",nullable=false) private AppointmentSlotEntity slot;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private AppointmentStatus status=AppointmentStatus.BOOKED;
 @Column(name="booking_source",nullable=false,length=16) private String bookingSource="ONLINE";
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @Column(name="cancelled_at") private LocalDateTime cancelledAt;
 @Column(name="cancellation_reason",length=300) private String cancellationReason;
 protected AppointmentEntity(){} public AppointmentEntity(PatientEntity patient,AppointmentSlotEntity slot,String source){this.patient=java.util.Objects.requireNonNull(patient);this.slot=java.util.Objects.requireNonNull(slot);this.bookingSource=source==null?"ONLINE":source;}
 public Long getId(){return id;} public PatientEntity getPatient(){return patient;} public AppointmentSlotEntity getSlot(){return slot;} public AppointmentStatus getStatus(){return status;} public void setStatus(AppointmentStatus v){status=java.util.Objects.requireNonNull(v);} public String getBookingSource(){return bookingSource;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getCancelledAt(){return cancelledAt;} public String getCancellationReason(){return cancellationReason;} public void cancel(String reason){if(status!=AppointmentStatus.BOOKED)throw new IllegalStateException("Only booked appointments can be cancelled.");status=AppointmentStatus.CANCELLED;cancelledAt=LocalDateTime.now();cancellationReason=reason;}
}
