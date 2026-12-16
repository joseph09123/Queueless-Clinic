
package clinic;

import java.time.LocalDateTime;

public class QueueEntry {
    private int queueID;
    private int queueNumber;
    private int patientID;
    private String queueStatus;
    private LocalDateTime checkInTime;

    public QueueEntry(int queueID, int queueNumber,
                    String queueStatus, LocalDateTime checkInTime) {
        this(queueID, queueNumber, 0, queueStatus, checkInTime);
    }

    public QueueEntry(int queueID, int queueNumber, int patientID,
                    String queueStatus, LocalDateTime checkInTime) {

        // Validate queue ID
        if (queueID <= 0) {
            System.out.println("Invalid queue ID.");
            return;
        }

        // Validate queue number
        if (queueNumber <= 0) {
            System.out.println("Invalid queue number.");
            return;
        }

        // Validate patient reference when supplied
        if (patientID < 0) {
            System.out.println("Invalid patient ID.");
            return;
        }

        // Validate queue status
        if (queueStatus == null || queueStatus.length() == 0) {
            System.out.println("Queue status cannot be empty.");
            return;
        }

        // Validate accepted queue status
        if (!(queueStatus.equals("Waiting") ||
                queueStatus.equals("Serving") ||
                queueStatus.equals("Completed") ||
                queueStatus.equals("Cancelled"))) {
            System.out.println("Invalid queue status.");
            return;
        }

        // Validate check-in time
        if (checkInTime == null) {
            System.out.println("Invalid check-in time.");
            return;
        }

        // Assign values if all information is valid
        this.queueID = queueID;
        this.queueNumber = queueNumber;
        this.patientID = patientID;
        this.queueStatus = queueStatus;
        this.checkInTime = checkInTime;
    }

    public int getQueueID() {
        return queueID;
    }

    public int getQueueNumber() {
        return queueNumber;
    }

    public void setQueueNumber(int queueNumber) {
        if (queueNumber <= 0) {
            throw new IllegalArgumentException("Queue number must be positive.");
        }
        this.queueNumber = queueNumber;
    }

    public int getPatientID() {
        return patientID;
    }

    public String getQueueStatus() {
        return queueStatus;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void updateQueueStatus(String queueStatus) {

        // Check if queue status is provided
        if (queueStatus == null || queueStatus.length() == 0) {
            System.out.println("Queue status cannot be empty.");
            return;
        }

        // Validate accepted queue status
        if (!(queueStatus.equals("Waiting") ||
                queueStatus.equals("Serving") ||
                queueStatus.equals("Completed") ||
                queueStatus.equals("Cancelled"))) {
            System.out.println("Invalid queue status.");
            return;
        }

        // Update queue status if valid
        this.queueStatus = queueStatus;

        System.out.println("Queue status updated successfully.");
    }
}
