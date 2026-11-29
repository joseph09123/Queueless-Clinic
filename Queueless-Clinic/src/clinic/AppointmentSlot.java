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

    public AppointmentSlot(int slotID, LocalDate slotDate,
                        LocalTime startTime, LocalTime endTime, int capacity) {
        this.slotID = slotID;
        this.slotDate = slotDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.bookedCount = 0;
    }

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

    public boolean checkAvailability() {
        return bookedCount < capacity;
    }

    public boolean reserveSlot() {
        if (checkAvailability()) {
            bookedCount++;
            return true;
        }

        return false;
    }

    public void releaseSlot() {
        if (bookedCount > 0) {
            bookedCount--;
        }
    }
}