package clinic.entity;

import jakarta.persistence.*;
import java.time.*;

@Entity @Table(name="weekly_schedules",uniqueConstraints=@UniqueConstraint(columnNames="day_of_week"))
public class ClinicScheduleEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Enumerated(EnumType.STRING) @Column(name="day_of_week",nullable=false,length=12) private DayOfWeek day;
 @Column(nullable=false) private boolean open;
 @Column(name="opening_time") private LocalTime openingTime; @Column(name="closing_time") private LocalTime closingTime; @Column(name="lunch_start") private LocalTime lunchStart; @Column(name="lunch_end") private LocalTime lunchEnd;
 @Column(name="slot_duration_minutes",nullable=false) private int slotDurationMinutes=60; @Column(nullable=false) private int capacity=1;
 protected ClinicScheduleEntity(){} public ClinicScheduleEntity(DayOfWeek day,boolean open,LocalTime opening,LocalTime closing,LocalTime lunchStart,LocalTime lunchEnd,int duration,int capacity){this.day=day;this.open=open;this.openingTime=opening;this.closingTime=closing;this.lunchStart=lunchStart;this.lunchEnd=lunchEnd;if(duration<5||duration>240)throw new IllegalArgumentException("Invalid slot duration.");if(capacity<1||capacity>100)throw new IllegalArgumentException("Invalid capacity.");this.slotDurationMinutes=duration;this.capacity=capacity;if(open&&(opening==null||closing==null||!closing.isAfter(opening)))throw new IllegalArgumentException("Invalid operating hours.");}
 public Long getId(){return id;} public DayOfWeek getDay(){return day;} public boolean isOpen(){return open;} public LocalTime getOpeningTime(){return openingTime;} public LocalTime getClosingTime(){return closingTime;} public LocalTime getLunchStart(){return lunchStart;} public LocalTime getLunchEnd(){return lunchEnd;} public int getSlotDurationMinutes(){return slotDurationMinutes;} public int getCapacity(){return capacity;}
}
