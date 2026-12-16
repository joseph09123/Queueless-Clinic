package clinic.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity @Table(name="appointment_slots", uniqueConstraints=@UniqueConstraint(name="uk_slot_service_doctor_time",columnNames={"service_id","doctor_id","slot_date","start_time"}), indexes=@Index(columnList="slot_date,start_time"))
public class AppointmentSlotEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="service_id",nullable=false) private ConsultationServiceEntity service;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="doctor_id") private DoctorEntity doctor;
 @Column(name="slot_date",nullable=false) private LocalDate date;
 @Column(name="start_time",nullable=false) private LocalTime startTime;
 @Column(name="end_time",nullable=false) private LocalTime endTime;
 @Column(nullable=false) private int capacity=1;
 @Column(name="booked_count",nullable=false) private int bookedCount;
 @Version private long version;
 @Column(nullable=false) private boolean available=true;
 protected AppointmentSlotEntity(){}
 public AppointmentSlotEntity(ConsultationServiceEntity service,DoctorEntity doctor,LocalDate date,LocalTime start,LocalTime end,int capacity){this.service=java.util.Objects.requireNonNull(service);this.doctor=doctor;this.date=java.util.Objects.requireNonNull(date);this.startTime=java.util.Objects.requireNonNull(start);this.endTime=java.util.Objects.requireNonNull(end);setCapacity(capacity);if(!end.isAfter(start))throw new IllegalArgumentException("Slot end must follow start.");}
 public Long getId(){return id;} public ConsultationServiceEntity getService(){return service;} public DoctorEntity getDoctor(){return doctor;} public LocalDate getDate(){return date;} public LocalTime getStartTime(){return startTime;} public LocalTime getEndTime(){return endTime;} public int getCapacity(){return capacity;} public void setCapacity(int v){if(v<1||v>100)throw new IllegalArgumentException("Capacity must be from 1 to 100.");capacity=v;} public int getBookedCount(){return bookedCount;} public long getVersion(){return version;} public boolean isAvailable(){return available;} public void setAvailable(boolean v){available=v;} public int getRemainingCapacity(){return Math.max(0,capacity-bookedCount);} public void reserve(){if(!available||bookedCount>=capacity)throw new IllegalStateException("This appointment slot is full or unavailable.");bookedCount++;} public void release(){if(bookedCount<=0)throw new IllegalStateException("Slot capacity is already empty.");bookedCount--;}
}
