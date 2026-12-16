
package clinic;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentSlot {

    private int slotID;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int capacity;
    private int bookedCount;
    private String consultationService;

    public AppointmentSlot(int slotID, LocalDate slotDate,
                        LocalTime startTime, LocalTime endTime,
                        int capacity, int bookedCount) {
        this(slotID, slotDate, startTime, endTime, capacity, bookedCount, "General Checkup");
    }

    public AppointmentSlot(int slotID, LocalDate slotDate, LocalTime startTime, LocalTime endTime, int capacity, int bookedCount, String consultationService) {

        // Validate slot ID
        if (slotID <= 0) {
            System.out.println("Invalid slot ID.");
            return;
        }

        // Validate slot date
        if (slotDate == null) {
            System.out.println("Slot date cannot be empty.");
            return;
        }

        // Validate start and end times
        if (startTime == null || endTime == null) {
            System.out.println("Start time and end time cannot be empty.");
            return;
        }

        // Validate that end time is later than start time
        if (!endTime.isAfter(startTime)) {
            System.out.println("End time must be later than start time.");
            return;
        }

        // Validate slot capacity
        if (capacity <= 0) {
            System.out.println("Capacity must be greater than zero.");
            return;
        }

        // Validate booked count
        if (bookedCount < 0 || bookedCount > capacity) {
            System.out.println("Invalid booked count.");
            return;
        }

        // Assign values if all information is valid
        this.slotID = slotID;
        this.slotDate = slotDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.bookedCount = bookedCount;
        this.consultationService = consultationService;
    }

    // Getters
    public int getSlotID() {
        return slotID;
    }

    public LocalDate getSlotDate() {
        return slotDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getBookedCount() {
        return bookedCount;
    }

    public String getConsultationService() { return consultationService; }

    // Check if the appointment slot has available space
    public boolean checkAvailability() {
        return bookedCount < capacity;
    }

    // Reserve an appointment slot
    public boolean reserveSlot() {

        // Check if the slot is already full
        if (bookedCount >= capacity) {
            System.out.println("Appointment slot is already full.");
            return false;
        }

        // Increase booked count if a slot is available
        bookedCount++;
        return true;
    }

    // Release a reserved appointment slot
    public void releaseSlot() {

        // Prevent booked count from becoming negative
        if (bookedCount <= 0) {
            System.out.println("No booked appointments to release.");
            return;
        }

        // Decrease booked count
        bookedCount--;
    }
}
