package clinic;

import java.time.LocalDateTime;

public class QueueEntry {
    private int queueID;
    private int queueNumber;
    private String queueStatus;
    private LocalDateTime checkInTime;

    public QueueEntry(int queueID, int queueNumber,
                    String queueStatus, LocalDateTime checkInTime) {
        this.queueID = queueID;
        this.queueNumber = queueNumber;
        this.queueStatus = queueStatus;
        this.checkInTime = checkInTime;
    }

    public int getQueueID() {
        return queueID;
    }

    public int getQueueNumber() {
        return queueNumber;
    }

    public String getQueueStatus() {
        return queueStatus;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void updateQueueStatus(String queueStatus) {
        this.queueStatus = queueStatus;
    }
}